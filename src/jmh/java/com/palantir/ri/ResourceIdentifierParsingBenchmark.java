/*
 * (c) Copyright 2026 Palantir Technologies Inc. All rights reserved.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.palantir.ri;

import java.util.Arrays;
import java.util.Collections;
import java.util.Random;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.Setup;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;

@State(Scope.Thread)
@Fork(1)
@Threads(1)
@SuppressWarnings({"DesignForExtension", "NullAway", "VisibilityModifier"})
public class ResourceIdentifierParsingBenchmark {
    @Param({"0", "1", "10", "100"})
    int invalidPercent;

    private final String[] inputs = new String[1_000];
    private int index;

    @Setup
    public void prepareInputs() {
        for (int i = 0; i < inputs.length; i++) {
            // Invalid inputs fail at the last character, after scanning the same length as valid inputs.
            inputs[i] = "ri.service.instance.type.8c51aa27-32f6-4d25-a3a5-966196e5" + (1_000 + i)
                    + (i % 100 < invalidPercent ? '!' : 'a');
        }
        Collections.shuffle(Arrays.asList(inputs), new Random(1));
    }

    private String nextInput() {
        if (index == inputs.length) {
            index = 0;
        }
        return inputs[index++];
    }

    @Benchmark
    public ResourceIdentifier validateThenParse() {
        String input = nextInput();
        return ResourceIdentifier.isValid(input) ? ResourceIdentifier.of(input) : null;
    }

    @Benchmark
    public ResourceIdentifier catchInvalid() {
        try {
            return ResourceIdentifier.of(nextInput());
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    @Benchmark
    public ResourceIdentifier tryOf() {
        return ResourceIdentifier.tryOf(nextInput());
    }
}
