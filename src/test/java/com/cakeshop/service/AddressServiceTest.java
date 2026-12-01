package com.cakeshop.service;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.fail;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.cakeshop.entity.Address;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.AddressMapper;
import java.util.Arrays;
import java.util.Collections;
import org.junit.Before;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

public class AddressServiceTest {

    private AddressMapper mapper;
    private AddressService service;

    @Before
    public void setUp() {
        mapper = mock(AddressMapper.class);
        service = new AddressService(mapper);
    }

    private Address address(int id, boolean def) {
        Address a = new Address();
        a.setAddressId(id);
        a.setUserId(7);
        a.setReceiver("Ann");
        a.setPhone("12345678");
        a.setDetail("12 Baker Street");
        a.setIsDefault(def ? 1 : 0);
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
    public void firstAddressBecomesTheDefault() {
        when(mapper.countByUser(7)).thenReturn(0L);
        service.add(7, " Ann ", "12345678", " 12 Baker Street ", false);
        ArgumentCaptor<Address> c = ArgumentCaptor.forClass(Address.class);
        verify(mapper).insert(c.capture());
        assertEquals(Integer.valueOf(1), c.getValue().getIsDefault());
        assertEquals("Ann", c.getValue().getReceiver());
        assertEquals("12 Baker Street", c.getValue().getDetail());
        verify(mapper).clearDefault(7);
    }

    @Test
    public void laterAddressesAreDefaultOnlyWhenAsked() {
        when(mapper.countByUser(7)).thenReturn(2L);
        service.add(7, "Ann", "12345678", "12 Baker Street", false);
        verify(mapper, never()).clearDefault(anyInt());

        service.add(7, "Ann", "12345678", "12 Baker Street", true);
        verify(mapper).clearDefault(7);
    }

    @Test
    public void rejectsBadInputAndTooManyAddresses() {
        when(mapper.countByUser(7)).thenReturn(1L);
        assertRejected(() -> service.add(7, "", "12345678", "12 Baker Street", false));
        assertRejected(() -> service.add(7, "Ann", "abc", "12 Baker Street", false));
        assertRejected(() -> service.add(7, "Ann", "12345678", "x", false));
        assertRejected(() -> service.add(7, "Ann", "12345678", new String(new char[181]).replace('\0', 'x'), false));
        when(mapper.countByUser(7)).thenReturn((long) AddressService.MAX_ADDRESSES);
        assertRejected(() -> service.add(7, "Ann", "12345678", "12 Baker Street", false));
        verify(mapper, never()).insert(any(Address.class));
    }

    @Test
    public void orderAddressLineAlwaysFitsTheOrderColumn() {
        Address a = address(1, true);
        a.setReceiver(new String(new char[50]).replace('\0', 'r'));
        a.setPhone(new String(new char[20]).replace('\0', '1'));
        a.setDetail(new String(new char[180]).replace('\0', 'd'));
        assertEquals(true, a.getOneLine().length() <= 255);
    }

    @Test
    public void cannotEditOrSelectSomeoneElsesAddress() {
        when(mapper.update(any(Address.class))).thenReturn(0);            // WHERE user_id = ... matched nothing
        assertRejected(() -> service.update(7, 99, "Ann", "12345678", "12 Baker Street"));

        when(mapper.selectOwned(99, 7)).thenReturn(null);
        assertRejected(() -> service.setDefault(7, 99));
        assertRejected(() -> service.delete(7, 99));
        verify(mapper, never()).clearDefault(anyInt());
        verify(mapper, never()).delete(anyInt(), anyInt());
    }

    @Test
    public void setDefaultMovesTheFlag() {
        when(mapper.selectOwned(5, 7)).thenReturn(address(5, false));
        service.setDefault(7, 5);
        verify(mapper).clearDefault(7);
        verify(mapper).setDefault(5, 7);
    }

    @Test
    public void deletingTheDefaultPromotesAnotherAddress() {
        when(mapper.selectOwned(5, 7)).thenReturn(address(5, true));
        when(mapper.selectByUser(7)).thenReturn(Arrays.asList(address(6, false)));
        service.delete(7, 5);
        verify(mapper).delete(5, 7);
        verify(mapper).setDefault(6, 7);
    }

    @Test
    public void deletingANormalAddressPromotesNothing() {
        when(mapper.selectOwned(5, 7)).thenReturn(address(5, false));
        service.delete(7, 5);
        verify(mapper).delete(5, 7);
        verify(mapper, never()).setDefault(anyInt(), anyInt());
    }

    @Test
    public void preferredIsTheFirstRowOrNull() {
        when(mapper.selectByUser(7)).thenReturn(Arrays.asList(address(5, true), address(4, false)));
        assertEquals(Integer.valueOf(5), service.preferred(7).getAddressId());
        when(mapper.selectByUser(8)).thenReturn(Collections.<Address>emptyList());
        assertNull(service.preferred(8));
    }
}
