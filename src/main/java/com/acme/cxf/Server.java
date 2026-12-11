package com.acme.cxf;

/** Convenient entry point matching the first, unsecured part of the lab. */
public final class Server {
    private Server() { }

    public static void main(String[] args) {
        SecureServer.main(args);
    }
}
