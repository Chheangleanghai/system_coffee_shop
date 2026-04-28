package com.cafe.adminsystem.service.impl;

import com.cafe.adminsystem.exception.ApiException;
import com.cafe.adminsystem.service.BakongService;
import org.springframework.http.HttpStatus;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import kh.gov.nbc.bakong_khqr.BakongKHQR;
import kh.gov.nbc.bakong_khqr.model.KHQRData;
import kh.gov.nbc.bakong_khqr.model.KHQRResponse;
import kh.gov.nbc.bakong_khqr.model.KHQRCurrency;
import kh.gov.nbc.bakong_khqr.model.MerchantInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Map;

@Service
public class BakongServiceImpl implements BakongService {
	private static final Logger log = LoggerFactory.getLogger(BakongServiceImpl.class);

	private final RestTemplate restTemplate;
	private final ObjectMapper objectMapper;

	@Value("${bakong.account:}")
	private String bakongAccountId;

	@Value("${bakong.merchant.name:Cafe Shop}")
	private String merchantName;

	@Value("${bakong.merchant.city:Phnom Penh}")
	private String merchantCity;

	@Value("${bakong.merchant.id:CAFE001}")
	private String merchantId;

	@Value("${bakong.acquiring.bank:Bakong}")
	private String acquiringBank;

	@Value("${bakong.api.url:https://api-bakong.nbc.gov.kh/v1}")
	private String apiBaseUrl;

	@Value("${bakong.token:}")
	private String apiToken;

	@Value("${bakong.qr.expiration.minutes:15}")
	private int qrExpirationMinutes;

	public BakongServiceImpl(RestTemplate restTemplate, ObjectMapper objectMapper) {
		this.restTemplate = restTemplate;
		this.objectMapper = objectMapper;
	}

	@Override
	public GeneratedKhqr generateMerchantPayment(String billNumber, BigDecimal amount, String currencyCode) {
		if (bakongAccountId == null || bakongAccountId.isBlank()) {
			throw new ApiException(HttpStatus.SERVICE_UNAVAILABLE,
					"Bakong is not configured: set bakong.account (Bakong ID)");
		}
		if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "Amount must be positive");
		}

		MerchantInfo info = new MerchantInfo();
		info.setBakongAccountId(bakongAccountId.trim());
		info.setMerchantName(merchantName);
		info.setMerchantCity(merchantCity);
		info.setMerchantId(merchantId);
		info.setAcquiringBank(acquiringBank);
		info.setBillNumber(billNumber);
		info.setAmount(amount.doubleValue());
		info.setCurrency(parseCurrency(currencyCode));
		long ttlMs = Math.max(1, qrExpirationMinutes) * 60_000L;
		info.setExpirationTimestamp(System.currentTimeMillis() + ttlMs);

		KHQRResponse<KHQRData> response = BakongKHQR.generateMerchant(info);
		KHQRData data = response != null ? response.getData() : null;
		if (data == null || data.getQr() == null || data.getQr().isBlank()) {
			String msg = response != null && response.getKHQRStatus() != null
					? response.getKHQRStatus().getMessage()
					: "KHQR generation failed";
			throw new ApiException(HttpStatus.BAD_REQUEST, msg != null ? msg : "KHQR generation failed");
		}
		return new GeneratedKhqr(data.getQr(), data.getMd5());
	}

	@Override
	public boolean checkPaidByMd5(String md5) {
		if (md5 == null || md5.isBlank() || apiToken == null || apiToken.isBlank()) {
			return false;
		}
		String base = apiBaseUrl.endsWith("/") ? apiBaseUrl.substring(0, apiBaseUrl.length() - 1) : apiBaseUrl;
		String url = base + "/check_transaction_by_md5";

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBearerAuth(apiToken.trim());
		HttpEntity<Map<String, String>> entity = new HttpEntity<>(Map.of("md5", md5.trim()), headers);

		try {
			ResponseEntity<String> res = restTemplate.exchange(url, HttpMethod.POST, entity, String.class);
			if (!res.getStatusCode().is2xxSuccessful() || res.getBody() == null) {
				return false;
			}
			JsonNode root = objectMapper.readTree(res.getBody());
			int responseCode = root.path("responseCode").asInt(-1);
			JsonNode data = root.get("data");
			boolean hasData = data != null && !data.isNull();
			if (data != null && data.isObject()) {
				hasData = data.size() > 0;
			}
			return responseCode == 0 && hasData;
		} catch (Exception e) {
			log.warn("Bakong check_transaction_by_md5 failed: {}", e.getMessage());
			return false;
		}
	}

	private static KHQRCurrency parseCurrency(String code) {
		if (code == null || code.isBlank()) {
			return KHQRCurrency.USD;
		}
		String c = code.trim().toUpperCase(Locale.ROOT);
		if ("KHR".equals(c)) {
			return KHQRCurrency.KHR;
		}
		return KHQRCurrency.USD;
	}
}
