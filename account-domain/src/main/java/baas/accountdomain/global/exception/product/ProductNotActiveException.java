package baas.accountdomain.global.exception.product;

import baas.accountdomain.global.exception.errorCode.ProductErrorCode;
import baas.common.error.BaseErrorException;

public class ProductNotActiveException extends BaseErrorException {

	public ProductNotActiveException() {
		super(ProductErrorCode.PRODUCT_NOT_ACTIVE);
	}
}
