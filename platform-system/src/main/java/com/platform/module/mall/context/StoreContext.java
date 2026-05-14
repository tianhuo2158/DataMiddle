package com.platform.module.mall.context;

/**
 * 门店上下文 - ThreadLocal
 * 每次请求通过 X-Store-Id Header 注入，Service层通过此类获取当前门店ID
 *
 * 使用方式：
 *   Long storeId = StoreContext.getStoreId();
 *
 * @author platform
 * @since 2026-04-29
 */
public class StoreContext {

    private static final ThreadLocal<Long> STORE_ID_HOLDER = new ThreadLocal<>();
    private static final ThreadLocal<String> STORE_CODE_HOLDER = new ThreadLocal<>();

    /** 设置当前门店ID */
    public static void setStoreId(Long storeId) {
        STORE_ID_HOLDER.set(storeId);
    }

    /** 获取当前门店ID，未设置时返回 null */
    public static Long getStoreId() {
        return STORE_ID_HOLDER.get();
    }

    /** 设置当前门店Code */
    public static void setStoreCode(String storeCode) {
        STORE_CODE_HOLDER.set(storeCode);
    }

    /** 获取当前门店Code */
    public static String getStoreCode() {
        return STORE_CODE_HOLDER.get();
    }

    /** 请求结束后必须清理，防止线程池复用导致数据污染 */
    public static void clear() {
        STORE_ID_HOLDER.remove();
        STORE_CODE_HOLDER.remove();
    }
}
