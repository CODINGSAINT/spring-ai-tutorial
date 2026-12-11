package tech.digitalyogi.rag;

public record WirelessChargingReply(String productId,String status, String reason) {
    public enum Status {
        SUPPORTED,
        UNSUPPORTED,
        UNKNOWN
    }
}

