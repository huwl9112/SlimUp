package com.slimup.integration.payment;

import com.alipay.api.AlipayApiException;
import com.alipay.api.AlipayClient;
import com.alipay.api.DefaultAlipayClient;
import com.alipay.api.request.AlipayTradeAppPayRequest;
import com.alipay.api.request.AlipayTradeRefundRequest;
import com.alipay.api.response.AlipayTradeAppPayResponse;
import com.alipay.api.response.AlipayTradeRefundResponse;
import com.slimup.common.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;

@Slf4j
@Service
public class AlipayService {

    @Value("${alipay.app-id}")
    private String appId;

    @Value("${alipay.private-key}")
    private String privateKey;

    @Value("${alipay.alipay-public-key}")
    private String alipayPublicKey;

    @Value("${alipay.notify-url}")
    private String notifyUrl;

    private AlipayClient alipayClient;

    @PostConstruct
    public void init() {
        if (appId != null && !appId.isEmpty()) {
            alipayClient = new DefaultAlipayClient(
                "https://openapi.alipay.com/gateway.do",
                appId,
                privateKey,
                "json",
                "UTF-8",
                alipayPublicKey,
                "RSA2"
            );
        }
    }

    /**
     * Create app payment order string
     */
    public String createAppPayOrder(String outTradeNo, BigDecimal amount, String subject) {
        if (alipayClient == null) {
            log.info("Dev mode - payment skipped for order: {}", outTradeNo);
            return "DEV_MODE_PAYMENT_STRING";
        }

        try {
            AlipayTradeAppPayRequest request = new AlipayTradeAppPayRequest();
            request.setNotifyUrl(notifyUrl);
            request.setBizContent("{" +
                "\"out_trade_no\":\"" + outTradeNo + "\"," +
                "\"total_amount\":" + amount + "," +
                "\"subject\":\"" + subject + "\"," +
                "\"product_code\":\"QUICK_MSECURITY_PAY\"" +
                "}");

            AlipayTradeAppPayResponse response = alipayClient.sdkExecute(request);
            if (response.isSuccess()) {
                log.info("Alipay order created: {}", outTradeNo);
                return response.getBody();
            } else {
                log.error("Alipay order failed: {} - {}", response.getCode(), response.getMsg());
                throw new BusinessException("PAYMENT_ERROR", "创建支付订单失败");
            }
        } catch (AlipayApiException e) {
            log.error("Alipay API error", e);
            throw new BusinessException("PAYMENT_ERROR", "支付服务异常");
        }
    }

    /**
     * Refund an order
     */
    public boolean refund(String outTradeNo, BigDecimal refundAmount, String outRequestNo) {
        if (alipayClient == null) {
            log.info("Dev mode - refund skipped for order: {}", outTradeNo);
            return true;
        }

        try {
            AlipayTradeRefundRequest request = new AlipayTradeRefundRequest();
            request.setBizContent("{" +
                "\"out_trade_no\":\"" + outTradeNo + "\"," +
                "\"refund_amount\":" + refundAmount + "," +
                "\"out_request_no\":\"" + outRequestNo + "\"" +
                "}");

            AlipayTradeRefundResponse response = alipayClient.execute(request);
            if (response.isSuccess()) {
                log.info("Alipay refund success: {}", outTradeNo);
                return true;
            } else {
                log.error("Alipay refund failed: {} - {}", response.getCode(), response.getMsg());
                return false;
            }
        } catch (AlipayApiException e) {
            log.error("Alipay refund error", e);
            return false;
        }
    }
}
