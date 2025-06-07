package baas.exchange.v2.config;

public final class ExchangeTopics {
    public static final String DEBITED     = "exchange-debited";
    public static final String RETRY       = "exchange-retry";
    public static final String CREDITED    = "exchange-credited";
    public static final String FAILED      = "exchange-failed";
    public static final String COMPENSATED = "exchange-compensated";

    private ExchangeTopics() {}
}
