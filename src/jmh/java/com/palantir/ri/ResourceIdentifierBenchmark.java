/*
 * (c) Copyright 2021 Palantir Technologies Inc. All rights reserved.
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

import java.util.concurrent.TimeUnit;
import org.openjdk.jmh.annotations.Benchmark;
import org.openjdk.jmh.annotations.BenchmarkMode;
import org.openjdk.jmh.annotations.Fork;
import org.openjdk.jmh.annotations.Mode;
import org.openjdk.jmh.annotations.OutputTimeUnit;
import org.openjdk.jmh.annotations.Param;
import org.openjdk.jmh.annotations.Scope;
import org.openjdk.jmh.annotations.State;
import org.openjdk.jmh.annotations.Threads;
import org.openjdk.jmh.profile.GCProfiler;
import org.openjdk.jmh.runner.Runner;
import org.openjdk.jmh.runner.options.Options;
import org.openjdk.jmh.runner.options.OptionsBuilder;

@State(Scope.Benchmark)
@Fork(1)
@Threads(1)
@SuppressWarnings({"DesignForExtension", "NullAway", "VisibilityModifier"})
public class ResourceIdentifierBenchmark {

    public enum Input {
        NO_INSTANCE("service", "", "type", "8c51aa27-32f6-4d25-a3a5-966196e57be3"),
        UUID("service", "instance", "type", "8c51aa27-32f6-4d25-a3a5-966196e57be3");

        private final String string;
        private final String service;
        private final String instance;
        private final String type;
        private final String locator;

        Input(String service, String instance, String type, String locator) {
            this.string = "ri." + service + "." + instance + "." + type + "." + locator;
            this.service = service;
            this.instance = instance;
            this.type = type;
            this.locator = locator;
        }
    }

    @Param
    Input input;

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    public ResourceIdentifier fromString() {
        return ResourceIdentifier.of(input.string);
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    public ResourceIdentifier fromComponents() {
        return ResourceIdentifier.of(input.service, input.instance, input.type, input.locator);
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    public ResourceIdentifier fromTwoLocatorComponents() {
        return ResourceIdentifier.of(input.service, input.instance, input.type, input.locator, "version");
    }

    @Benchmark
    @BenchmarkMode(Mode.AverageTime)
    @OutputTimeUnit(TimeUnit.NANOSECONDS)
    public ResourceIdentifier fromThreeLocatorComponents() {
        return ResourceIdentifier.of(input.service, input.instance, input.type, input.locator, "version", "123456");
    }

    public static void main(String[] _args) throws Exception {
        Options opt = new OptionsBuilder()
                .include(ResourceIdentifierBenchmark.class.getSimpleName())
                .addProfiler(GCProfiler.class)
                .build();
        new Runner(opt).run();
    }
}
