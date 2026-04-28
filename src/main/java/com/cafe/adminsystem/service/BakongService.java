package com.cafe.adminsystem.service;

import java.math.BigDecimal;

public interface BakongService {

	GeneratedKhqr generateMerchantPayment(String billNumber, BigDecimal amount, String currencyCode);

	/**
	 * Calls Bakong API {@code check_transaction_by_md5}. Returns false if not configured or on error.
	 */
	boolean checkPaidByMd5(String md5);

	record GeneratedKhqr(String qr, String md5) {
	}
}
