package baas.account.global.exception.product;

import baas.account.global.exception.errorCode.ProductErrorCode;
import baas.common.error.BaseErrorException;

public class ProductNotActiveException extends BaseErrorException {

	public static final ProductNotActiveException EXCEPTION = new ProductNotActiveException();

	private ProductNotActiveException() {
		super(ProductErrorCode.PRODUCT_NOT_ACTIVE);
	}
}
