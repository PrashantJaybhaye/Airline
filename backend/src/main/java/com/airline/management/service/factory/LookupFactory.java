package com.airline.management.service.factory;

import com.airline.management.constant.ErrorCodeEnum;
import com.airline.management.exception.AirlineException;
import com.airline.management.service.helper.BookingTokenPrototype;
import com.airline.management.service.interfaces.LookupStrategy;
import com.airline.management.util.CommonUtil;
import java.util.Locale;
import java.util.Map;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Component;

/**
 * Factory demonstrating both Spring Dependency Injection (Map of LookupStrategy beans)
 * and Dependency Lookup (ApplicationContext.getBean and ObjectProvider).
 */
@Component
public class LookupFactory {

    private final Map<String, LookupStrategy> strategyMap;
    private final ApplicationContext applicationContext;
    private final ObjectProvider<BookingTokenPrototype> tokenPrototypeProvider;

    public LookupFactory(
            Map<String, LookupStrategy> strategyMap,
            ApplicationContext applicationContext,
            ObjectProvider<BookingTokenPrototype> tokenPrototypeProvider) {
        this.strategyMap = strategyMap;
        this.applicationContext = applicationContext;
        this.tokenPrototypeProvider = tokenPrototypeProvider;
    }

    /**
     * Resolves the strategy bean dynamically from the Spring ApplicationContext after verifying
     * it exists in the DI-injected strategy map.
     */
    public LookupStrategy resolveStrategy(String rawType) {
        String normalizedType = CommonUtil.safeTrim(rawType).toUpperCase(Locale.ENGLISH);
        if (!strategyMap.containsKey(normalizedType)) {
            throw new AirlineException(
                    ErrorCodeEnum.INVALID_LOOKUP_TYPE,
                    "Unsupported lookup type '" + rawType + "'. Allowed: " + strategyMap.keySet());
        }
        return applicationContext.getBean(normalizedType, LookupStrategy.class);
    }

    /**
     * Retrieves a fresh prototype bean instance via Spring ObjectProvider lookup.
     */
    public BookingTokenPrototype lookupFreshTokenPrototype() {
        return tokenPrototypeProvider.getObject();
    }
}
