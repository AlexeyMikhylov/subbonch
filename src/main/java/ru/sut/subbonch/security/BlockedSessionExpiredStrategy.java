package ru.sut.subbonch.security;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.session.SessionInformationExpiredEvent;
import org.springframework.security.web.session.SessionInformationExpiredStrategy;
import org.springframework.stereotype.Component;
import ru.sut.subbonch.repository.UserRepository;

/**
 * При истечении сессии (в т.ч. после блокировки админом) отправляет на /login.
 * Если пользователь заблокирован — кладёт причину в сессию, чтобы login.html показал её.
 */
@Component
public class BlockedSessionExpiredStrategy implements SessionInformationExpiredStrategy {

    private final UserRepository userRepository;

    public BlockedSessionExpiredStrategy(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void onExpiredSessionDetected(SessionInformationExpiredEvent event) throws IOException, ServletException {
        HttpServletRequest request = event.getRequest();
        HttpServletResponse response = event.getResponse();

        String email = extractEmail(event.getSessionInformation().getPrincipal());
        if (email != null) {
            userRepository.findByEmail(email).ifPresent(user -> {
                if (user.isBlocked()) {
                    String reason = user.getBlockReason();
                    request.getSession().setAttribute(LoginFailureHandler.SESSION_BLOCK_REASON,
                            reason == null || reason.isBlank() ? "Аккаунт заблокирован" : reason);
                }
            });
        }

        response.sendRedirect(request.getContextPath() + "/login?expired");
    }

    private static String extractEmail(Object principal) {
        if (principal instanceof UserDetails details) {
            return details.getUsername();
        }
        if (principal instanceof String s && !"anonymousUser".equals(s)) {
            return s;
        }
        return null;
    }
}
