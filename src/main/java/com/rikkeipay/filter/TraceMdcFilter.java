package com.rikkeipay.filter;

import io.opentelemetry.api.trace.Span;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filter trich xuat TraceId tu OpenTelemetry Span va nap vao SLF4J MDC.
 * Dam bao moi dong log trong cung 1 request deu mang cung trace_id.
 *
 * Kieu OncePerRequestFilter dam bao filter chi chay mot lan moi HTTP request.
 */
@Component
@Order(1)
public class TraceMdcFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(TraceMdcFilter.class);
    private static final String MDC_TRACE_KEY = "trace_id";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Trich xuat TraceId tu OpenTelemetry Span hien tai
        String traceId = Span.current().getSpanContext().getTraceId();

        // Co che an toan: bat buoc dung try-finally de dam bao MDC.clear() luon chay
        // Neu khong clear, ThreadLocal se bi o nhiem giua cac request trong Tomcat Thread Pool
        try {
            MDC.put(MDC_TRACE_KEY, traceId);
            log.debug("MDC trace_id da duoc nap: {}", traceId);
            filterChain.doFilter(request, response);
        } finally {
            // Quan trong: xoa MDC de tranh ro ri bo nho va nhiem cheo du lieu
            // khi Tomcat tai su dung thread nay cho request tiep theo
            MDC.clear();
        }
    }
}
