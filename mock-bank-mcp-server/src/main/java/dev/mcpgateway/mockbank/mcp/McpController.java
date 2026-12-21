package dev.mcpgateway.mockbank.mcp;

import dev.mcpgateway.mockbank.jsonrpc.JsonRpcError;
import dev.mcpgateway.mockbank.jsonrpc.JsonRpcProtocolException;
import dev.mcpgateway.mockbank.jsonrpc.JsonRpcRequest;
import dev.mcpgateway.mockbank.jsonrpc.JsonRpcResponse;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;
import tools.jackson.databind.node.NullNode;

/**
 * Único endpoint del transporte Streamable HTTP.
 *
 * <p>Recibimos el body como String (y no como un DTO) a propósito: si dejáramos que Spring lo
 * deserializara, un JSON roto provocaría un 400 de Spring ANTES de llegar aquí, con un body que no es
 * JSON-RPC. Parseándolo nosotros podemos responder el -32700 que exige el protocolo.
 *
 * <p>Códigos HTTP:
 * <ul>
 *   <li>400: el mensaje no se puede aceptar como JSON-RPC (-32700, -32600).</li>
 *   <li>200: el mensaje es válido; la respuesta JSON-RPC puede contener igualmente un "error" (-32601...).</li>
 *   <li>405: GET /mcp lo responde Spring solo, porque aún no ofrecemos stream SSE.</li>
 * </ul>
 */
@RestController
public class McpController {

    private final JsonMapper jsonMapper;
    private final McpDispatcher dispatcher;

    public McpController(JsonMapper jsonMapper, McpDispatcher dispatcher) {
        this.jsonMapper = jsonMapper;
        this.dispatcher = dispatcher;
    }

    @PostMapping(path = "/mcp",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<JsonRpcResponse> handle(@RequestBody(required = false) String body) {
        if (body == null || body.isBlank()) {
            return parseError();
        }
        final JsonNode tree;
        try {
            tree = jsonMapper.readTree(body);
        } catch (JacksonException e) {
            return parseError();
        }

        final JsonRpcRequest request;
        try {
            request = JsonRpcRequest.fromJson(tree);
        } catch (JsonRpcProtocolException e) {
            return ResponseEntity.badRequest().body(JsonRpcResponse.failure(e.id(), e.error()));
        }

        // TODO paso 1.2: una notificación (sin id) no debe recibir respuesta JSON-RPC, sino 202 sin body.
        return ResponseEntity.ok(dispatcher.dispatch(request));
    }

    private static ResponseEntity<JsonRpcResponse> parseError() {
        // Sin JSON válido no podemos saber el id: JSON-RPC manda responder con "id": null.
        return ResponseEntity.badRequest()
                .body(JsonRpcResponse.failure(NullNode.getInstance(), JsonRpcError.parseError()));
    }
}
