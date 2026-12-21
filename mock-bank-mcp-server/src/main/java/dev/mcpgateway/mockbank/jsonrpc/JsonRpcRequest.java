package dev.mcpgateway.mockbank.jsonrpc;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.node.NullNode;

/**
 * Request (o notificación) JSON-RPC 2.0 ya validada.
 *
 * @param id     string o entero; {@code null} en Java significa que el campo NO venía: es una notificación
 * @param method nombre del método MCP, p. ej. "tools/call"
 * @param params objeto de parámetros, o {@code null} si no venía
 */
public record JsonRpcRequest(JsonNode id, String method, JsonNode params) {

    public boolean isNotification() {
        return id == null;
    }

    /**
     * Valida la estructura del mensaje. No sabe nada de MCP: solo aplica las reglas de JSON-RPC 2.0
     * más dos restricciones que añade MCP (sin batches, id nunca null).
     */
    public static JsonRpcRequest fromJson(JsonNode node) {
        if (node.isArray()) {
            // JSON-RPC permite batches, pero MCP los eliminó en la revisión 2025-06-18.
            throw invalid(NullNode.getInstance(), "batch requests are not supported");
        }
        if (!node.isObject()) {
            throw invalid(NullNode.getInstance(), "message must be a JSON object");
        }

        JsonNode id = node.get("id"); // Java null = campo ausente; NullNode = "id": null
        if (id != null && !(id.isString() || id.isIntegralNumber())) {
            // MCP exige que el id sea string o entero, nunca null ni decimal.
            throw invalid(NullNode.getInstance(), "id must be a string or an integer");
        }
        JsonNode responseId = id != null ? id : NullNode.getInstance();

        JsonNode version = node.get("jsonrpc");
        if (version == null || !version.isString() || !"2.0".equals(version.stringValue())) {
            throw invalid(responseId, "jsonrpc must be \"2.0\"");
        }

        JsonNode method = node.get("method");
        if (method == null || !method.isString() || method.stringValue().isBlank()) {
            throw invalid(responseId, "method must be a non-empty string");
        }

        JsonNode params = node.get("params");
        if (params != null && !params.isObject()) {
            // JSON-RPC también admite arrays, pero en MCP params es siempre un objeto.
            throw invalid(responseId, "params must be an object");
        }

        return new JsonRpcRequest(id, method.stringValue(), params);
    }

    private static JsonRpcProtocolException invalid(JsonNode id, String detail) {
        return new JsonRpcProtocolException(id, JsonRpcError.invalidRequest(detail));
    }
}
