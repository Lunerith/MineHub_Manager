package com.minehub.minecraftmanager.admin.interfaces.websocket;

import com.minehub.minecraftmanager.admin.application.keeper.KeeperAuthenticationService;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.WebSocketHandler;
import org.springframework.web.socket.server.HandshakeInterceptor;
import java.util.List;
import java.util.Map;

/**
 * 在 WebSocket 握手时验证 Keeper 凭证
 *
 * @author 超超热爱生活
 * @since 1.0.0
 */

@Component
@RequiredArgsConstructor
public class KeeperHandshakeInterceptor implements HandshakeInterceptor {

    private final KeeperAuthenticationService authenticationService;
    public static final String IDENTITY = KeeperHandshakeInterceptor.class.getName() + ".identity";

    /**
     * 验证请求头中的连接密钥
     *
     * @param request    握手请求
     * @param response   握手响应
     * @param wsHandler  WebSocket 处理器
     * @param attributes 会话属性
     */
    @Override
    public boolean beforeHandshake(ServerHttpRequest request,
                                   @NonNull ServerHttpResponse response,
                                   @NonNull WebSocketHandler wsHandler,
                                   @NonNull Map<String, Object> attributes
    ) {
        List<String> values = request.getHeaders().get(HttpHeaders.AUTHORIZATION);
        if (values == null || values.size() != 1 || !values.getFirst().startsWith("Bearer ")) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
        var identity = authenticationService.authenticate(values.getFirst().substring(7));
        if (identity.isEmpty()) {
            response.setStatusCode(HttpStatus.UNAUTHORIZED);
            return false;
        }
        attributes.put(IDENTITY, identity.get());
        return true;
    }

    /**
     * 完成握手后的处理
     *
     * @param request   握手请求
     * @param response  握手响应
     * @param wsHandler WebSocket 处理器
     * @param exception 握手异常
     */
    @Override
    public void afterHandshake(@NonNull ServerHttpRequest request,
                               @NonNull ServerHttpResponse response,
                               @NonNull WebSocketHandler wsHandler, Exception exception
    ) {}
}
