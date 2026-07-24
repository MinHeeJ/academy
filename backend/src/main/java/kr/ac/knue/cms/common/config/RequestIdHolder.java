package kr.ac.knue.cms.common.config;

final class RequestIdHolder {
    private static final ThreadLocal<String> CURRENT = new ThreadLocal<>();

    private RequestIdHolder() {
    }

    static void set(String requestId) {
        CURRENT.set(requestId);
    }

    static String current() {
        return CURRENT.get();
    }

    static void clear() {
        CURRENT.remove();
    }
}
