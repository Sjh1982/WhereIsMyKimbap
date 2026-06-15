package com.kimbap.infrastructure.database;

import com.navercorp.fixturemonkey.FixtureMonkey;
import com.navercorp.fixturemonkey.api.introspector.ConstructorPropertiesArbitraryIntrospector;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConvenienceProductCatalogTest {
    private final ConvenienceProductCatalog catalog = new ConvenienceProductCatalog();

    @Test
    void catalogContainsNonFoodConvenienceProducts() {
        List<String> productNames = catalog.normalProducts().stream()
                .map(ConvenienceProductCatalog.ProductSpec::name)
                .toList();

        assertTrue(productNames.stream().anyMatch(name -> name.contains("충전") || name.contains("이어폰")));
        assertTrue(productNames.stream().anyMatch(name -> name.contains("물티슈") || name.contains("마스크")));
        assertTrue(productNames.stream().anyMatch(name -> name.contains("볼펜") || name.contains("노트")));
        assertTrue(productNames.stream().anyMatch(name -> name.contains("우산") || name.contains("핫팩")));
    }

    @Test
    void fixtureMonkeyCanGenerateConvenienceProductFixture() {
        FixtureMonkey fixtureMonkey = FixtureMonkey.builder()
                .objectIntrospector(ConstructorPropertiesArbitraryIntrospector.INSTANCE)
                .build();

        ConvenienceProductCatalog.ProductSpec product = fixtureMonkey
                .giveMeBuilder(ConvenienceProductCatalog.ProductSpec.class)
                .set("name", "휴대용 손소독제")
                .set("price", 2900)
                .set("rare", false)
                .sample();

        assertFalse(product.name().isBlank());
        assertTrue(product.price() > 0);
    }
}
