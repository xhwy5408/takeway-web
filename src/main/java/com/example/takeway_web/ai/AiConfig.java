package com.example.takeway_web.ai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

import java.net.InetSocketAddress;
import java.net.Proxy;
import java.net.SocketAddress;
import java.time.Duration;

/**
 * AI 模块配置：提供专用于 LLM API 调用的 RestTemplate。
 * 仅当 ai.llm.enabled=true 时生效。
 */
@Configuration
@ConditionalOnProperty(name = "ai.llm.enabled", havingValue = "true")
public class AiConfig {

    @Bean
    public RestTemplate restTemplate(
            @Value("${ai.llm.timeout:15000}") int timeoutMs,
            @Value("${ai.llm.proxy-host:}") String proxyHost,
            @Value("${ai.llm.proxy-port:0}") int proxyPort) {

        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(timeoutMs));
        factory.setReadTimeout(Duration.ofMillis(timeoutMs));

        if (proxyHost != null && !proxyHost.isBlank() && proxyPort > 0) {
            SocketAddress addr = new InetSocketAddress(proxyHost, proxyPort);
            factory.setProxy(new Proxy(Proxy.Type.HTTP, addr));
        }

        return new RestTemplate(factory);
    }
}
