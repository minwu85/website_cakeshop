package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Admin;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.AdminMapper;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/** Pure unit tests with a mocked mapper. */
public class AdminServiceTest {

    private AdminMapper mapper;
    private PasswordEncoder encoder;
    private AdminService service;

    @Before
    public void setUp() {
        mapper = mock(AdminMapper.class);
        encoder = new BCryptPasswordEncoder();
        service = new AdminService(mapper, encoder);
        stub(1, Admin.ROLE_SUPER, 1);   // admin 1 = the acting super admin
        stub(2, Admin.ROLE_NORMAL, 1);  // admin 2 = a normal admin
        stub(3, Admin.ROLE_SUPER, 1);   // admin 3 = a second super admin
    }

    private Admin stub(int id, String role, int status) {
        Admin a = new Admin();
        a.setAdminId(id);
        a.setAdminName("admin" + id);
        a.setRole(role);
        a.setStatus(status);
        a.setAdminPwd(encoder.encode("oldpassword"));
        when(mapper.selectById(id)).thenReturn(a);
        return a;
    }

    private void assertRejected(Runnable r) {
        try {
            r.run();
            fail("expected BusinessException");
        } catch (BusinessException expected) {
            // ok
        }
    }

    @Test
    public void onlyActiveSuperAdminsMayManageAdmins() {
        assertRejected(() -> service.list(2));                 // normal admin
        stub(4, Admin.ROLE_SUPER, 0);                          // disabled super admin
        assertRejected(() -> service.list(4));
        assertRejected(() -> service.list(null));
        assertRejected(() -> service.list(99));                // unknown
        assertEquals(0, service.list(1).size());               // mock returns an empty list
        verify(mapper, never()).insert(any(Admin.class));
    }

    @Test
    public void createsAdminWithHashedPassword() {
        // The service clears the hash from the object it returns, and a captor keeps the SAME object,
        // so read the hash at the moment of the insert instead of afterwards.
        final String[] hashAtInsert = new String[1];
        org.mockito.Mockito.doAnswer(inv -> {
            hashAtInsert[0] = ((Admin) inv.getArgument(0)).getAdminPwd();
            return 1;
        }).when(mapper).insert(any(Admin.class));

        Admin returned = service.create(1, " newadmin ", "longpassword", "New Admin", "n@x.com", "NORMAL");

        ArgumentCaptor<Admin> c = ArgumentCaptor.forClass(Admin.class);
        verify(mapper).insert(c.capture());
        assertEquals("newadmin", c.getValue().getAdminName());
        assertEquals("NORMAL", c.getValue().getRole());
        assertTrue(encoder.matches("longpassword", hashAtInsert[0]));
        assertNull("the returned object must not carry the hash", returned.getAdminPwd());
    }

    @Test
    public void createRejectsBadInputAndDuplicates() {
        assertRejected(() -> service.create(1, "ab", "longpassword", "", "", "NORMAL"));       // short name
        assertRejected(() -> service.create(1, "bad name", "longpassword", "", "", "NORMAL")); // characters
        assertRejected(() -> service.create(1, "okname", "short", "", "", "NORMAL"));          // short password
        assertRejected(() -> service.create(1, "okname", "longpassword", "", "not-mail", "NORMAL"));
        assertRejected(() -> service.create(1, "okname", "longpassword", "", "", "GOD"));      // unknown role
        assertRejected(() -> service.create(2, "okname", "longpassword", "", "", "NORMAL"));   // actor is not super
        verify(mapper, never()).insert(any(Admin.class));

        org.mockito.Mockito.doThrow(new DuplicateKeyException("dup")).when(mapper).insert(any(Admin.class));
        assertRejected(() -> service.create(1, "okname", "longpassword", "", "", "NORMAL"));
    }

    @Test
    public void cannotDisableYourselfOrTheLastSuperAdmin() {
        assertRejected(() -> service.setActive(1, 1, false));                 // yourself
        when(mapper.selectActiveSuperIdsForUpdate()).thenReturn(Collections.singletonList(3));
        assertRejected(() -> service.setActive(1, 3, false));                 // 3 is the only active super
        verify(mapper, never()).updateStatus(anyInt(), anyInt());
    }

    @Test
    public void canDisableASuperAdminWhenAnotherRemains() {
        when(mapper.selectActiveSuperIdsForUpdate()).thenReturn(Arrays.asList(1, 3));
        service.setActive(1, 3, false);
        verify(mapper).updateStatus(3, 0);
    }

    @Test
    public void canDisableNormalAdminsAndEnableAgain() {
        service.setActive(1, 2, false);
        verify(mapper).updateStatus(2, 0);
        service.setActive(1, 2, true);
        verify(mapper).updateStatus(2, 1);
    }

    @Test
    public void roleRules() {
        when(mapper.selectActiveSuperIdsForUpdate()).thenReturn(Arrays.asList(1, 3));
        assertRejected(() -> service.update(1, 1, "", "", "", "", "NORMAL"));  // own role
        service.update(1, 3, "Real", "", "", "", "NORMAL");                    // demote the other super
        verify(mapper).updateProfile(any(Admin.class));

        when(mapper.selectActiveSuperIdsForUpdate()).thenReturn(Collections.singletonList(3));
        assertRejected(() -> service.update(1, 3, "", "", "", "", "NORMAL"));  // would leave no super
    }

    @Test
    public void resetPasswordNeedsSuperAndLongPassword() {
        assertRejected(() -> service.resetPassword(2, 3, "longpassword"));
        assertRejected(() -> service.resetPassword(1, 2, "short"));
        service.resetPassword(1, 2, "brandnewpass");
        ArgumentCaptor<String> hash = ArgumentCaptor.forClass(String.class);
        verify(mapper).updatePassword(org.mockito.ArgumentMatchers.eq(2), hash.capture());
        assertTrue(encoder.matches("brandnewpass", hash.getValue()));
    }

    @Test
    public void changeOwnPasswordChecksTheCurrentPassword() {
        assertRejected(() -> service.changeOwnPassword(2, "wrong", "newpassword1", "newpassword1"));
        assertRejected(() -> service.changeOwnPassword(2, "oldpassword", "newpassword1", "different12"));
        assertRejected(() -> service.changeOwnPassword(2, "oldpassword", "short", "short"));
        verify(mapper, never()).updatePassword(anyInt(), anyString());

        service.changeOwnPassword(2, "oldpassword", "newpassword1", "newpassword1");
        verify(mapper).updatePassword(org.mockito.ArgumentMatchers.eq(2), anyString());
    }

    @Test
    public void findNeverReturnsThePasswordHash() {
        Admin a = service.find(1, 2);
        assertNull(a.getAdminPwd());
    }

    @Test
    public void allThreeRolesCanBeAssignedAndOthersCannot() {
        for (String role : new String[]{"SUPER", "MANAGER", "STAFF"}) {
            service.create(1, "u" + role.toLowerCase(), "longpassword", "", "", role);
        }
        assertRejected(() -> service.create(1, "rooty", "longpassword", "", "", "ROOT"));
        assertRejected(() -> service.create(1, "rooty", "longpassword", "", "", ""));
    }

    @Test
    public void ownProfileChangesOnlyNamePhoneAndEmail() {
        service.updateOwnProfile(2, " Sam Lee ", "+1 555 1234", "sam@example.com");
        ArgumentCaptor<Admin> c = ArgumentCaptor.forClass(Admin.class);
        verify(mapper).updateOwnProfile(c.capture());
        assertEquals("Sam Lee", c.getValue().getRealName());
        assertEquals("sam@example.com", c.getValue().getEmail());
        assertNull(c.getValue().getRole());   // the role is not part of this update
        verify(mapper, never()).updateProfile(any());
        assertRejected(() -> service.updateOwnProfile(2, "", "", "not-mail"));
        assertRejected(() -> service.updateOwnProfile(2, "", "abc", ""));
    }

    @Test
    public void disabledAdminCannotEditOwnProfile() {
        stub(9, Admin.ROLE_STAFF, 0);
        assertRejected(() -> service.updateOwnProfile(9, "X", "", ""));
    }
}
