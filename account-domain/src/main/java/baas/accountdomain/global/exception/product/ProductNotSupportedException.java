package baas.accountdomain.global.exception.product;

import baas.accountdomain.global.exception.errorCode.ProductErrorCode;
import baas.common.error.BaseErrorException;

public class ProductNotSupportedException extends BaseErrorException {

	public ProductNotSupportedException() {
		super(ProductErrorCode.PRODUCT_NOT_FOUND);
	}
}
