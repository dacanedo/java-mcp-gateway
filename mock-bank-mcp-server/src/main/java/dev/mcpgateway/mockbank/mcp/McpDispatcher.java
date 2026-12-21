package dev.mcpgateway.mockbank.mcp;

import dev.mcpgateway.mockbank.jsonrpc.JsonRpcError;
import dev.mcpgateway.mockbank.jsonrpc.JsonRpcRequest;
import dev.mcpgateway.mockbank.jsonrpc.JsonRpcResponse;
import org.springframework.stereotype.Component;

/**
 * Decide qué código ejecutar según el "method" del mensaje. Es el equivalente MCP del enrutado por URL
 * de una API REST: aquí todo entra por POST /mcp y el enrutado ocurre dentro del body.
 */
@Component
public class McpDispatcher {

    public JsonRpcResponse dispatch(JsonRpcRequest request) {
        return switch (request.method()) {
            // initialize, tools/list y tools/call se implementan más tarde
            default -> JsonRpcResponse.failure(request.id(), JsonRpcError.methodNotFound(request.method()));
        };
    }
}
