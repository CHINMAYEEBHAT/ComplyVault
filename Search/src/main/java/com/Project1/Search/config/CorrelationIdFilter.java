//package com.Project1.Search.config;
//
//import jakarta.servlet.FilterChain;
//import jakarta.servlet.ServletException;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.servlet.http.HttpServletResponse;
//import org.slf4j.MDC;
//import org.springframework.web.filter.OncePerRequestFilter;
//
//import java.io.IOException;
//import java.util.UUID;
//
//public class CorrelationIdFilter extends OncePerRequestFilter {
//
//    @Override
//    protected void doFilterInternal(HttpServletRequest req, HttpServletResponse res, FilterChain chain)
//            throws ServletException, IOException {
//        String cid = req.getHeader("X-Correlation-Id");
//        if (cid == null || cid.isEmpty()) {
//            cid = UUID.randomUUID().toString();
//        }
//        MDC.put("cid", cid);
//        try {
//            chain.doFilter(req, res);
//        } finally {
//            MDC.remove("cid");
//        }
//    }
//}
