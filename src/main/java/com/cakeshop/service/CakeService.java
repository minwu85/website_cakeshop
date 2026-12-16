package com.cakeshop.service;

import com.cakeshop.entity.Cake;
import com.cakeshop.exception.BusinessException;
import com.cakeshop.mapper.CakeMapper;
import com.cakeshop.mapper.CakeTypeMapper;
import com.cakeshop.util.Page;
import java.math.BigDecimal;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class CakeService {

    private static final Pattern CODE = Pattern.compile("^[A-Za-z0-9_-]{2,20}$");
    private static final BigDecimal MAX_PRICE = new BigDecimal("99999999.99");

    private final CakeMapper cakeMapper;
    private final CakeTypeMapper typeMapper;
    private final ImageStorageService images;

    public CakeService(CakeMapper cakeMapper, CakeTypeMapper typeMapper, ImageStorageService images) {
        this.cakeMapper = cakeMapper;
        this.typeMapper = typeMapper;
        this.images = images;
    }

    // ---------- customer side ----------

    public static final int PAGE_SIZE = 12;

    public static final List<String> SORTS = java.util.Arrays.asList("new", "priceAsc", "priceDesc", "rating", "name");
    public static final List<String> TAGS = java.util.Arrays.asList("BESTSELLER", "NEW", "SEASONAL");

    public Page<Cake> pageForCustomers(Integer typeId, String keyword, String sort, int requestedPage) {
        String kw = blankToNull(keyword);
        String order = SORTS.contains(sort) ? sort : "new";
        long total = cakeMapper.countList(typeId, kw, true);
        int pageNo = Page.clamp(requestedPage, total, PAGE_SIZE);
        List<Cake> items = cakeMapper.selectList(typeId, kw, true, Page.offset(pageNo, PAGE_SIZE), PAGE_SIZE, order);
        return new Page<>(items, pageNo, PAGE_SIZE, total);
    }

    public List<Cake> latest(int limit) {
        return cakeMapper.selectLatest(limit);
    }

    /** Cakes with a badge (BESTSELLER, NEW or SEASONAL) for the home page rows. */
    public List<Cake> withTag(String tag, int limit) {
        return cakeMapper.selectByTag(tag, limit);
    }

    public List<Cake> related(Cake cake, int limit) {
        return cake.getTypeId() == null ? java.util.Collections.<Cake>emptyList()
                : cakeMapper.selectRelated(cake.getTypeId(), cake.getCakeId(), limit);
    }

    /** Returns a listed cake, or null when it does not exist or is unlisted. */
    public Cake findListed(Integer id) {
        Cake c = id == null ? null : cakeMapper.selectById(id);
        return c != null && c.getStatus() != null && c.getStatus() == 1 ? c : null;
    }

    // ---------- admin side ----------

    // ---------- admin product table (1.3.0) ----------

    public static final int ADMIN_PAGE_SIZE = 20;
    public static final List<String> ADMIN_STATES = java.util.Arrays.asList("ALL", "LISTED", "UNLISTED", "LOW", "SOLDOUT");
    public static final List<String> ADMIN_SORTS = java.util.Arrays.asList("new", "name", "priceAsc", "priceDesc", "stockAsc", "stockDesc");
    public static final List<String> BULK_ACTIONS = java.util.Arrays.asList("LIST", "UNLIST", "TAG_BESTSELLER", "TAG_NEW", "TAG_SEASONAL", "TAG_NONE");
    public static final int BULK_MAX = 100;

    public Page<Cake> pageForAdmin(Integer typeId, String keyword, String state, String sort, int requestedPage) {
        String kw = blankToNull(keyword);
        String st = ADMIN_STATES.contains(state) ? state : "ALL";
        String so = ADMIN_SORTS.contains(sort) ? sort : "new";
        long total = cakeMapper.countAdmin(typeId, kw, st);
        int pageNo = Page.clamp(requestedPage, total, ADMIN_PAGE_SIZE);
        return new Page<>(cakeMapper.selectAdminPage(typeId, kw, st, so, Page.offset(pageNo, ADMIN_PAGE_SIZE), ADMIN_PAGE_SIZE),
                pageNo, ADMIN_PAGE_SIZE, total);
    }

    public java.util.Map<String, Object> adminCounts() {
        return cakeMapper.adminCounts();
    }

    /** Quick stock edit. Fails (instead of overwriting) when the stock changed since the admin loaded the page. */
    public void setStockIfSeen(Integer cakeId, Integer stock, Integer seen) {
        if (cakeId == null || stock == null || seen == null) {
            throw new BusinessException("Please enter the new stock number.");
        }
        range(stock, 0, 100000, "Stock must be 0-100000.");
        if (cakeMapper.updateStockIfSeen(cakeId, stock, seen) == 0) {
            throw new BusinessException("The stock was changed meanwhile (maybe a customer just bought this cake). Please check the new number and try again.");
        }
    }

    /** One action for many cakes at once. Returns how many rows were touched. */
    public int bulk(String action, List<Integer> ids) {
        if (!BULK_ACTIONS.contains(action)) {
            throw new BusinessException("Please choose what to do with the selected cakes.");
        }
        if (ids == null || ids.isEmpty()) {
            throw new BusinessException("Please tick at least one cake.");
        }
        if (ids.size() > BULK_MAX) {
            throw new BusinessException("Please select at most " + BULK_MAX + " cakes at a time.");
        }
        switch (action) {
            case "LIST": return cakeMapper.updateStatusBulk(ids, 1);
            case "UNLIST": return cakeMapper.updateStatusBulk(ids, 0);
            case "TAG_BESTSELLER": return cakeMapper.updateTagBulk(ids, "BESTSELLER");
            case "TAG_NEW": return cakeMapper.updateTagBulk(ids, "NEW");
            case "TAG_SEASONAL": return cakeMapper.updateTagBulk(ids, "SEASONAL");
            default: return cakeMapper.updateTagBulk(ids, null);
        }
    }

    public List<Cake> listForAdmin() {
        return cakeMapper.selectList(null, null, false, 0, null, "new"); // no limit: the admin sees every cake
    }

    public Cake findForAdmin(Integer id) {
        return id == null ? null : cakeMapper.selectById(id);
    }

    public void setListed(Integer id, boolean listed) {
        cakeMapper.updateStatus(id, listed ? 1 : 0);
    }

    /** Creates (cakeId == null) or updates a cake. A new picture replaces the old one; none keeps it. */
    public Cake save(Cake cake, MultipartFile picture) {
        validate(cake);

        String oldImage = null;
        if (cake.getCakeId() != null) {
            Cake existing = cakeMapper.selectById(cake.getCakeId());
            if (existing == null) {
                throw new BusinessException("That cake no longer exists.");
            }
            oldImage = existing.getImage();
        }

        String newImage = null;
        if (picture != null && !picture.isEmpty()) {
            newImage = images.store(picture);
        }
        cake.setImage(newImage); // null on update = keep the old picture

        try {
            if (cake.getCakeId() == null) {
                cakeMapper.insert(cake);
            } else {
                cakeMapper.update(cake);
            }
        } catch (DuplicateKeyException e) {
            images.deleteQuietly(newImage);
            throw new BusinessException("Cake code " + cake.getCakeCode() + " is already used.");
        } catch (RuntimeException e) {
            images.deleteQuietly(newImage);
            throw e;
        }
        if (newImage != null && oldImage != null) {
            images.deleteQuietly(oldImage);
        }
        return cake;
    }

    // ---------- validation ----------

    void validate(Cake c) {
        c.setCakeCode(trim(c.getCakeCode()));
        c.setCakeName(trim(c.getCakeName()));
        c.setSize(blankToNull(trim(c.getSize())));
        c.setIngredients(blankToNull(trim(c.getIngredients())));
        c.setAllergens(blankToNull(trim(c.getAllergens())));
        c.setDescription(blankToNull(trim(c.getDescription())));
        c.setStorageTip(blankToNull(trim(c.getStorageTip())));

        if (c.getCakeCode() == null || !CODE.matcher(c.getCakeCode()).matches()) {
            throw new BusinessException("Cake code must be 2-20 letters, digits, - or _ (e.g. C001).");
        }
        if (c.getCakeName() == null || c.getCakeName().isEmpty() || c.getCakeName().length() > 100) {
            throw new BusinessException("Cake name is required (max 100 characters).");
        }
        if (c.getTypeId() == null || typeMapper.selectById(c.getTypeId()) == null) {
            throw new BusinessException("Please choose a valid cake type.");
        }
        BigDecimal p = c.getPrice();
        if (p == null || p.signum() <= 0 || p.scale() > 2 || p.compareTo(MAX_PRICE) > 0) {
            throw new BusinessException("Price must be greater than 0 with at most 2 decimals.");
        }
        range(c.getMakeHours(), 0, 720, "Making time (hours) must be 0-720.");
        range(c.getStorageDays(), 0, 365, "Storage days must be 0-365.");
        range(c.getStock(), 0, 100000, "Stock must be 0-100000.");
        if (c.getStatus() == null || (c.getStatus() != 0 && c.getStatus() != 1)) {
            throw new BusinessException("Status must be listed or unlisted.");
        }
        c.setTag(blankToNull(trim(c.getTag())));
        if (c.getTag() != null && !TAGS.contains(c.getTag())) {
            throw new BusinessException("Badge must be Bestseller, New, Seasonal or empty.");
        }
        maxLen(c.getSize(), 50, "Size");
        maxLen(c.getIngredients(), 2000, "Ingredients");
        maxLen(c.getAllergens(), 2000, "Allergens");
        maxLen(c.getDescription(), 2000, "Description");
        maxLen(c.getStorageTip(), 255, "Storage tip");
    }

    private static void range(Integer v, int min, int max, String msg) {
        if (v == null || v < min || v > max) {
            throw new BusinessException(msg);
        }
    }

    private static void maxLen(String v, int max, String field) {
        if (v != null && v.length() > max) {
            throw new BusinessException(field + " is too long (max " + max + " characters).");
        }
    }

    private static String trim(String s) {
        return s == null ? null : s.trim();
    }

    private static String blankToNull(String s) {
        return s == null || s.trim().isEmpty() ? null : s.trim();
    }
}
