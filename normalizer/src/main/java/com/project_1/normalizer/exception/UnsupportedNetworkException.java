package com.project_1.normalizer.exception;

public class UnsupportedNetworkException extends NormalizerException {
    public UnsupportedNetworkException(String network) {
        super("UNSUPPORTED_NETWORK", "No adapter found for network: " + network, network);
    }
}
