package com.gov.chengdu.config;

import jakarta.annotation.PostConstruct;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;

/**
 * 响应过滤器：将所有 JSON 响应中的 OSS 直链 URL 改写为 /files/image/{objectKey} 代理 URL
 */
@Slf4j
@Component
@Order(Ordered.LOWEST_PRECEDENCE - 5)
public class OssUrlRewriteFilter implements Filter {

    @Value("${aliyun.oss.bucket-name:}")
    private String bucketName;

    @Value("${aliyun.oss.endpoint:}")
    private String endpoint;

    private String ossPrefix;
    private static final String PROXY_PREFIX = "/files/image/";
    private boolean enabled = false;

    @PostConstruct
    public void init() {
        if (bucketName != null && !bucketName.isEmpty() && endpoint != null && !endpoint.isEmpty()) {
            this.ossPrefix = "https://" + bucketName + "." + endpoint + "/";
            this.enabled = true;
            log.info("OSS URL 重写已启用: {} → {}", ossPrefix, PROXY_PREFIX);
        } else {
            log.info("OSS 未配置，URL 重写已禁用");
        }
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        if (!enabled || !(response instanceof HttpServletResponse httpResponse)) {
            chain.doFilter(request, response);
            return;
        }

        String contentType = httpResponse.getContentType();
        if (contentType == null || !contentType.contains("application/json")) {
            chain.doFilter(request, response);
            return;
        }

        CaptureResponseWrapper wrapper = new CaptureResponseWrapper(httpResponse);
        chain.doFilter(request, wrapper);

        byte[] originalData = wrapper.getCaptureAsBytes();
        String originalJson = new String(originalData, StandardCharsets.UTF_8);
        String rewrittenJson = originalJson.replace(ossPrefix, PROXY_PREFIX);

        byte[] rewrittenData = rewrittenJson.getBytes(StandardCharsets.UTF_8);
        httpResponse.setContentLength(rewrittenData.length);
        httpResponse.getOutputStream().write(rewrittenData);
        httpResponse.getOutputStream().flush();
    }

    private static class CaptureResponseWrapper extends HttpServletResponseWrapper {
        private final ByteArrayOutputStream capture;
        private ServletOutputStream capturedOutputStream;
        private PrintWriter capturedWriter;

        public CaptureResponseWrapper(HttpServletResponse response) {
            super(response);
            capture = new ByteArrayOutputStream();
        }

        @Override
        public ServletOutputStream getOutputStream() {
            if (capturedWriter != null) {
                throw new IllegalStateException("getWriter() already called");
            }
            if (capturedOutputStream == null) {
                capturedOutputStream = new ServletOutputStream() {
                    @Override
                    public void write(int b) throws IOException {
                        capture.write(b);
                    }
                    @Override
                    public boolean isReady() { return true; }
                    @Override
                    public void setWriteListener(WriteListener listener) {}
                };
            }
            return capturedOutputStream;
        }

        @Override
        public PrintWriter getWriter() throws IOException {
            if (capturedOutputStream != null) {
                throw new IllegalStateException("getOutputStream() already called");
            }
            if (capturedWriter == null) {
                capturedWriter = new PrintWriter(new OutputStreamWriter(capture, StandardCharsets.UTF_8));
            }
            return capturedWriter;
        }

        public byte[] getCaptureAsBytes() throws IOException {
            if (capturedWriter != null) {
                capturedWriter.close();
            }
            if (capturedOutputStream != null) {
                capturedOutputStream.close();
            }
            return capture.toByteArray();
        }
    }
}
