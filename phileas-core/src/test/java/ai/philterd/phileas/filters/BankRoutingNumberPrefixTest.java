/*
 *     Copyright 2026 Philterd, LLC @ https://www.philterd.ai
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *          http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package ai.philterd.phileas.filters;

import ai.philterd.phileas.model.filtering.Span;
import ai.philterd.phileas.services.filters.regex.BankRoutingNumberFilter;
import ai.philterd.phileas.services.strategies.rules.BankRoutingNumberFilterStrategy;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;

/**
 * A routing number passes the checksum and starts with 00 to 12, 21 to 32, 61 to 72, or 80. See issue #615.
 */
class BankRoutingNumberPrefixTest extends AbstractFilterTest {

    private List<String> routingNumbers(final String text) throws Exception {
        final FilterConfiguration configuration = new FilterConfiguration.FilterConfigurationBuilder()
                .withStrategies(List.of(new BankRoutingNumberFilterStrategy()))
                .withWindowSize(windowSize)
                .build();
        return new BankRoutingNumberFilter(configuration).filter(contextService, getPolicy(), "context", PIECE, text)
                .getSpans().stream().map(Span::getText).toList();
    }

    @ParameterizedTest
    @ValueSource(strings = {"123456780", "001234561", "120000003", "210000007", "320000007", "610000005", "720000005",
            "800000006"})
    void aNumberWithAnAssignedPrefixIsFound(final String number) throws Exception {
        Assertions.assertEquals(List.of(number), routingNumbers("routing " + number + " today"));
    }

    /**
     * Each of these passes the checksum.
     */
    @ParameterizedTest
    @ValueSource(strings = {"130000006", "200000004", "330000000", "600000002", "730000008", "790000006", "810000009",
            "990000013", "000000000"})
    void aNumberWithAnUnassignedPrefixOrAllZerosIsNotFound(final String number) throws Exception {
        Assertions.assertEquals(List.of(), routingNumbers("routing " + number + " today"));
    }

}
