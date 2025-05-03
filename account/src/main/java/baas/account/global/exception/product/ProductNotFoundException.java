package baas.account.global.exception.product;

import baas.account.global.exception.errorCode.ProductErrorCode;
import baas.common.error.BaseErrorException;

public class ProductNotFoundException extends BaseErrorException {

	public static final BaseErrorException EXCEPTION = new ProductNotFoundException();

	private ProductNotFoundException() {
		super(ProductErrorCode.PRODUCT_NOT_FOUND);
	}
}
