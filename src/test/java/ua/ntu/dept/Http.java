package ua.ntu.dept;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.FilterChain;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletContext;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import ua.ntu.dept.model.User;
import ua.ntu.dept.service.Services;
import ua.ntu.dept.util.CsrfTokens;

/**
 * Тестові «двійники» HTTP-об’єктів контейнера (запит, відповідь, сесія, контекст),
 * побудовані на java.lang.reflect.Proxy. Дають змогу перевіряти фільтри й сервлети
 * без запуску Tomcat.
 */
public final class Http {

    private Http() {
    }

    /** Сесія. */
    public static final class Session {
        public final Map<String, Object> attributes = new HashMap<>();
        public boolean invalidated;
        public final HttpSession proxy = (HttpSession) Proxy.newProxyInstance(
                Http.class.getClassLoader(), new Class<?>[] {HttpSession.class}, (p, m, a) -> {
                    switch (m.getName()) {
                        case "getAttribute":
                            return attributes.get(a[0]);
                        case "setAttribute":
                            attributes.put((String) a[0], a[1]);
                            return null;
                        case "removeAttribute":
                            attributes.remove(a[0]);
                            return null;
                        case "invalidate":
                            invalidated = true;
                            attributes.clear();
                            return null;
                        default:
                            return null;
                    }
                });
    }

    /** Відповідь: запам’ятовує все, що зробив сервлет. */
    public static final class Response {
        public String redirect;
        public Integer error;
        public Integer status;
        public String forwardedTo;
        public final Map<String, String> headers = new HashMap<>();
        public final HttpServletResponse proxy = (HttpServletResponse) Proxy.newProxyInstance(
                Http.class.getClassLoader(), new Class<?>[] {HttpServletResponse.class}, (p, m, a) -> {
                    switch (m.getName()) {
                        case "sendRedirect":
                            redirect = (String) a[0];
                            return null;
                        case "sendError":
                            error = (Integer) a[0];
                            return null;
                        case "setStatus":
                            status = (Integer) a[0];
                            return null;
                        case "setHeader":
                            headers.put((String) a[0], (String) a[1]);
                            return null;
                        default:
                            return null;
                    }
                });
    }

    /** Запит. */
    public static final class Request {
        public final String method;
        public final String path;
        public final Map<String, String> params = new HashMap<>();
        public final Map<String, Object> attributes = new HashMap<>();
        public Session session;
        public final Response response;
        public HttpServletRequest proxy;

        Request(String method, String path, Response response) {
            this.method = method;
            this.path = path;
            this.response = response;
            this.proxy = (HttpServletRequest) Proxy.newProxyInstance(
                    Http.class.getClassLoader(), new Class<?>[] {HttpServletRequest.class}, handler());
        }

        public Request param(String name, String value) {
            params.put(name, value);
            return this;
        }

        public Request withSession() {
            if (session == null) {
                session = new Session();
            }
            return this;
        }

        public Request loggedIn(User user) {
            withSession();
            session.attributes.put("user", user);
            session.attributes.put(CsrfTokens.SESSION_ATTRIBUTE, "token-123");
            return this;
        }

        public Request withCsrf() {
            withSession();
            session.attributes.putIfAbsent(CsrfTokens.SESSION_ATTRIBUTE, "token-123");
            params.put(CsrfTokens.PARAMETER, "token-123");
            return this;
        }

        private InvocationHandler handler() {
            return (p, m, a) -> {
                switch (m.getName()) {
                    case "getMethod":
                        return method;
                    case "getServletPath":
                        return path;
                    case "getPathInfo":
                        return null;
                    case "getContextPath":
                        return "/dept";
                    case "getParameter":
                        return params.get(a[0]);
                    case "getAttribute":
                        return attributes.get(a[0]);
                    case "setAttribute":
                        attributes.put((String) a[0], a[1]);
                        return null;
                    case "getSession":
                        if (a == null || (Boolean) a[0]) {
                            withSession();
                        }
                        return session == null ? null : session.proxy;
                    case "changeSessionId":
                        return "new-session-id";
                    case "getRequestDispatcher":
                        final String target = (String) a[0];
                        return Proxy.newProxyInstance(Http.class.getClassLoader(),
                                new Class<?>[] {RequestDispatcher.class}, (pp, mm, aa) -> {
                                    response.forwardedTo = target;
                                    return null;
                                });
                    default:
                        return null;
                }
            };
        }
    }

    public static Request get(String path) {
        return new Request("GET", path, new Response());
    }

    public static Request post(String path) {
        return new Request("POST", path, new Response());
    }

    /** Ланцюжок фільтрів, що фіксує, чи було передано керування далі. */
    public static final class Chain {
        public boolean called;
        public final FilterChain proxy = (req, res) -> called = true;
    }

    /** ServletConfig з контекстом, у якому зареєстровано сервіси. */
    public static ServletConfig config(Services services) {
        Map<String, Object> ctxAttrs = new HashMap<>();
        ctxAttrs.put(Services.KEY, services);
        ServletContext ctx = (ServletContext) Proxy.newProxyInstance(Http.class.getClassLoader(),
                new Class<?>[] {ServletContext.class}, (p, m, a) -> {
                    if ("getAttribute".equals(m.getName())) {
                        return ctxAttrs.get(a[0]);
                    }
                    if ("setAttribute".equals(m.getName())) {
                        ctxAttrs.put((String) a[0], a[1]);
                    }
                    return null;
                });
        return (ServletConfig) Proxy.newProxyInstance(Http.class.getClassLoader(),
                new Class<?>[] {ServletConfig.class}, (p, m, a) -> "getServletContext".equals(m.getName()) ? ctx : null);
    }

    /** Список для зручності тестів, що збирають значення. */
    public static <T> List<T> listOf() {
        return new ArrayList<>();
    }
}
