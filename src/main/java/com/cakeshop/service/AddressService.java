package com.cakeshop.service;

import com.cakeshop.entity.Address;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.AddressMapper;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** A customer's address book. Every method takes the signed-in user's id and only ever touches that user's rows. */
@Service
public class AddressService {

    public static final int MAX_ADDRESSES = 10;
    private static final Pattern PHONE = Pattern.compile("^[0-9+\\-\\s]{6,20}$");

    private final AddressMapper mapper;

    public AddressService(AddressMapper mapper) {
        this.mapper = mapper;
    }

    public List<Address> list(Integer userId) {
        return mapper.selectByUser(userId);
    }

    /** The default address, else the newest one, else null. */
    public Address preferred(Integer userId) {
        List<Address> all = mapper.selectByUser(userId);
        return all.isEmpty() ? null : all.get(0); // the query puts the default first
    }

    @Transactional
    public void add(Integer userId, String receiver, String phone, String detail, boolean makeDefault) {
        Address a = build(null, userId, receiver, phone, detail);
        long count = mapper.countByUser(userId);
        if (count >= MAX_ADDRESSES) {
            throw BusinessException.of("err.address.limit", MAX_ADDRESSES);
        }
        boolean asDefault = makeDefault || count == 0; // the first address is always the default
        if (asDefault) {
            mapper.clearDefault(userId);
        }
        a.setIsDefault(asDefault ? 1 : 0);
        mapper.insert(a);
    }

    @Transactional
    public void update(Integer userId, Integer addressId, String receiver, String phone, String detail) {
        Address a = build(addressId, userId, receiver, phone, detail);
        if (mapper.update(a) == 0) {
            throw BusinessException.of("err.address.notFound");
        }
    }

    @Transactional
    public void setDefault(Integer userId, Integer addressId) {
        if (addressId == null || mapper.selectOwned(addressId, userId) == null) {
            throw BusinessException.of("err.address.notFound");
        }
        mapper.clearDefault(userId);
        mapper.setDefault(addressId, userId);
    }

    @Transactional
    public void delete(Integer userId, Integer addressId) {
        Address a = addressId == null ? null : mapper.selectOwned(addressId, userId);
        if (a == null) {
            throw BusinessException.of("err.address.notFound");
        }
        mapper.delete(addressId, userId);
        if (a.isDefaultAddress()) { // keep one default: promote the newest remaining address
            List<Address> rest = mapper.selectByUser(userId);
            if (!rest.isEmpty()) {
                mapper.setDefault(rest.get(0).getAddressId(), userId);
            }
        }
    }

    private static Address build(Integer id, Integer userId, String receiver, String phone, String detail) {
        String r = receiver == null ? "" : receiver.trim();
        String p = phone == null ? "" : phone.trim();
        String d = detail == null ? "" : detail.trim();
        if (r.isEmpty() || r.length() > 50) {
            throw BusinessException.of("err.address.receiver");
        }
        if (!PHONE.matcher(p).matches()) {
            throw BusinessException.of("err.phone.invalid");
        }
        if (d.length() < 5 || d.length() > 180) { // 50 + 20 + 180 + separators still fits the 255-character order address
            throw BusinessException.of("err.address.detail");
        }
        Address a = new Address();
        a.setAddressId(id);
        a.setUserId(userId);
        a.setReceiver(r);
        a.setPhone(p);
        a.setDetail(d);
        return a;
    }
}
