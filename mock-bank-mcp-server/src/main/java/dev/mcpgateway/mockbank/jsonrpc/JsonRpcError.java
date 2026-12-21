package dev.mcpgateway.mockbank.jsonrpc;

/**
 * Objeto "error" de JSON-RPC 2.0. Los códigos -32768..-32000 están reservados por la especificación.
 */
public record JsonRpcError(int code, String message) {

    /** El body no es JSON válido. */
    public static final int PARSE_ERROR = -32700;
    /** Es JSON, pero no es un mensaje JSON-RPC válido (falta "jsonrpc", "method" no es string...). */
    public static final int INVALID_REQUEST = -32600;
    /** Mensaje válido, pero el método no existe en este servidor. */
    public static final int METHOD_NOT_FOUND = -32601;
    /** Método válido, parámetros incorrectos (p. ej. una tool que no existe). */
    public static final int INVALID_PARAMS = -32602;
    /** Fallo inesperado dentro del servidor. */
    public static final int INTERNAL_ERROR = -32603;

    public static JsonRpcError parseError() {
        return new JsonRpcError(PARSE_ERROR, "Parse error");
    }

    public static JsonRpcError invalidRequest(String detail) {
        return new JsonRpcError(INVALID_REQUEST, "Invalid Request: " + detail);
    }

    public static JsonRpcError methodNotFound(String method) {
        return new JsonRpcError(METHOD_NOT_FOUND, "Method not found: " + method);
    }
}
