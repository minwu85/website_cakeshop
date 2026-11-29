package com.cakeshop.util;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.List;
import javax.servlet.http.HttpServletRequest;
import org.springframework.ui.Model;

/** One page of a list plus the numbers needed to draw "Previous / Next". */
public class Page<T> {

    private final List<T> items;
    private final int pageNo;
    private final int pageSize;
    private final long total;

    public Page(List<T> items, int pageNo, int pageSize, long total) {
        this.items = items;
        this.pageNo = pageNo;
        this.pageSize = pageSize;
        this.total = total;
    }

    public List<T> getItems() { return items; }
    public int getPageNo() { return pageNo; }
    public int getPageSize() { return pageSize; }
    public long getTotal() { return total; }
    public int getTotalPages() { return totalPages(total, pageSize); }

    public static int totalPages(long total, int pageSize) {
        return (int) Math.max(1, (total + pageSize - 1) / pageSize);
    }

    /** Keeps a requested page number (maybe 0, negative or far too big) inside 1..totalPages. */
    public static int clamp(int requested, long total, int pageSize) {
        return Math.max(1, Math.min(requested, totalPages(total, pageSize)));
    }

    public static int offset(int pageNo, int pageSize) {
        return (pageNo - 1) * pageSize;
    }

    /** Puts pageNo, totalPages and pagerBase (e.g. "/shop/cakes?typeId=2&") into the model for common/pager.jsp. */
    public void addTo(Model model, HttpServletRequest request, String path, String... keyValuePairs) {
        model.addAttribute("pageNo", pageNo);
        model.addAttribute("totalPages", getTotalPages());
        model.addAttribute("pagerBase", base(request.getContextPath() + path, keyValuePairs));
    }

    /** Builds "path?k1=v1&k2=v2&" with URL-encoded values; null or empty values are skipped. */
    static String base(String path, String... keyValuePairs) {
        StringBuilder sb = new StringBuilder(path).append('?');
        try {
            for (int i = 0; i + 1 < keyValuePairs.length; i += 2) {
                String v = keyValuePairs[i + 1];
                if (v != null && !v.isEmpty()) {
                    sb.append(keyValuePairs[i]).append('=').append(URLEncoder.encode(v, "UTF-8")).append('&');
                }
            }
        } catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e); // UTF-8 always exists
        }
        return sb.toString();
    }
}
