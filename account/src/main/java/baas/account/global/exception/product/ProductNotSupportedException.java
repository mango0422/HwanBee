package baas.account.global.exception.product;

import baas.account.global.exception.errorCode.ProductErrorCode;
import baas.common.error.BaseErrorException;

public class ProductNotSupportedException extends BaseErrorException {

	public static final BaseErrorException EXCEPTION = new ProductNotSupportedException();

	private ProductNotSupportedException() {
		super(ProductErrorCode.PRODUCT_NOT_FOUND);
	}
}
