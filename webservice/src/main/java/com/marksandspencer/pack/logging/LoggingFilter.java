package com.marksandspencer.pack.logging;

import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.web.filter.OncePerRequestFilter;


import javax.servlet.Filter;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.FilterChain;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.UUID;

public class LoggingFilter extends OncePerRequestFilter {

    Logger logger = LoggerFactory.getLogger(LoggingFilter.class);

    private String appUuidKey;

    private String gatewayCorrelationKey;

    public LoggingFilter(final String appUuidKey, final String gatewayCorrelationKey) {
        this.appUuidKey = appUuidKey;
        this.gatewayCorrelationKey = gatewayCorrelationKey;
    }

    @Override
    protected void doFilterInternal(final HttpServletRequest request, final HttpServletResponse response, final FilterChain filterChain) throws ServletException, IOException {
        try {
            final String token = isGatewayCorrelationKeyValid(request)
                    ? request.getHeader(gatewayCorrelationKey) :
                    UUID.randomUUID().toString().toUpperCase().replace("-", "");
            MDC.put(appUuidKey, token);
            response.addHeader(appUuidKey, token);
            filterChain.doFilter(request, response);
        } finally {
            MDC.clear();
        }
    }

    private boolean isGatewayCorrelationKeyValid(final HttpServletRequest request) {
        return !StringUtils.isEmpty(gatewayCorrelationKey) && !StringUtils.isEmpty(request.getHeader(gatewayCorrelationKey));
    }
}
