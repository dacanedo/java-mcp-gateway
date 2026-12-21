package dev.mcpgateway.mockbank.jsonrpc;

import com.fasterxml.jackson.annotation.JsonInclude;
import tools.jackson.databind.JsonNode;

/**
 * Respuesta JSON-RPC 2.0: lleva el mismo "id" que la request y EXACTAMENTE uno de "result" o "error".
 *
 * <p>El id es un {@link JsonNode} y no un Long: JSON-RPC permite string o número, y hay que devolverlo
 * tal cual llegó. Si no se pudo leer el id (JSON roto), se responde con {@code "id": null}
 * ({@code NullNode}), que se serializa aunque {@code result}/{@code error} se omitan cuando son null.
 */
public record JsonRpcResponse(
        String jsonrpc,
        JsonNode id,
        @JsonInclude(JsonInclude.Include.NON_NULL) JsonNode result,
        @JsonInclude(JsonInclude.Include.NON_NULL) JsonRpcError error) {

    private static final String VERSION = "2.0";

    public static JsonRpcResponse success(JsonNode id, JsonNode result) {
        return new JsonRpcResponse(VERSION, id, result, null);
    }

    public static JsonRpcResponse failure(JsonNode id, JsonRpcError error) {
        return new JsonRpcResponse(VERSION, id, null, error);
    }
}
