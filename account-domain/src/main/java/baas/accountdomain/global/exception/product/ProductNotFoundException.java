package baas.accountdomain.global.exception.product;

import baas.accountdomain.global.exception.errorCode.ProductErrorCode;
import baas.common.error.BaseErrorException;

public class ProductNotFoundException extends BaseErrorException {

	public ProductNotFoundException() {
		super(ProductErrorCode.PRODUCT_NOT_FOUND);
	}
}
