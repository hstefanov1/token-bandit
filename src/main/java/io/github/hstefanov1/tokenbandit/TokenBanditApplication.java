package io.github.hstefanov1.tokenbandit;

import io.quarkus.runtime.Quarkus;
import io.quarkus.runtime.annotations.QuarkusMain;

@QuarkusMain
public class TokenBanditApplication {

    public static void main(String[] args) {
        Quarkus.run(args);
    }
}
