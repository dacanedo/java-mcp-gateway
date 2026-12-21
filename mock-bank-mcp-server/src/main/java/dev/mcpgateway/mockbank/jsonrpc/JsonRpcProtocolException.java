package dev.mcpgateway.mockbank.jsonrpc;

import tools.jackson.databind.JsonNode;

/**
 * El mensaje recibido no cumple JSON-RPC 2.0. Lleva el id con el que hay que responder
 * (NullNode si no se pudo determinar) y el error a devolver.
 */
public class JsonRpcProtocolException extends RuntimeException {

    private final transient JsonNode id;
    private final JsonRpcError error;

    public JsonRpcProtocolException(JsonNode id, JsonRpcError error) {
        super(error.message());
        this.id = id;
        this.error = error;
    }

    public JsonNode id() {
        return id;
    }

    public JsonRpcError error() {
        return error;
    }
}
