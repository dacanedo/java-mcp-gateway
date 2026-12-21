package dev.mcpgateway.mockbank.mcp;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Cada test documenta un mensaje que viaja por el cable y la respuesta exacta que esperamos.
 * content().json(...) compara en modo "lenient": los campos esperados deben estar, se permiten extra.
 */
@WebMvcTest(McpController.class)
@Import(McpDispatcher.class)
class McpControllerTest {

    @Autowired
    MockMvc mvc;

    private ResultActions postMcp(String body) throws Exception {
        return mvc.perform(post("/mcp")
                .contentType(MediaType.APPLICATION_JSON)
                .accept(MediaType.APPLICATION_JSON, MediaType.TEXT_EVENT_STREAM)
                .content(body));
    }

    @Test
    void unknownMethodReturnsMethodNotFoundWithSameNumericId() throws Exception {
        postMcp("""
                {"jsonrpc":"2.0","id":1,"method":"foo/bar"}""")
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"jsonrpc":"2.0","id":1,"error":{"code":-32601}}"""));
    }

    @Test
    void stringIdIsEchoedBackAsString() throws Exception {
        postMcp("""
                {"jsonrpc":"2.0","id":"req-abc","method":"foo/bar"}""")
                .andExpect(status().isOk())
                .andExpect(content().json("""
                        {"id":"req-abc","error":{"code":-32601}}"""));
    }

    @Test
    void malformedJsonReturnsParseErrorWithNullId() throws Exception {
        postMcp("{\"jsonrpc\":\"2.0\",")
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {"jsonrpc":"2.0","id":null,"error":{"code":-32700}}"""));
    }

    @Test
    void emptyBodyReturnsParseError() throws Exception {
        postMcp("")
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {"id":null,"error":{"code":-32700}}"""));
    }

    @Test
    void batchArrayIsRejected() throws Exception {
        postMcp("""
                [{"jsonrpc":"2.0","id":1,"method":"foo/bar"}]""")
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {"id":null,"error":{"code":-32600}}"""));
    }

    @Test
    void wrongJsonRpcVersionIsInvalidRequestKeepingTheId() throws Exception {
        postMcp("""
                {"jsonrpc":"1.0","id":7,"method":"foo/bar"}""")
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {"id":7,"error":{"code":-32600}}"""));
    }

    @Test
    void nullIdIsInvalidInMcp() throws Exception {
        postMcp("""
                {"jsonrpc":"2.0","id":null,"method":"foo/bar"}""")
                .andExpect(status().isBadRequest())
                .andExpect(content().json("""
                        {"id":null,"error":{"code":-32600}}"""));
    }

    @Test
    void errorResponseHasNoResultField() throws Exception {
        // "result" y "error" son mutuamente excluyentes en JSON-RPC.
        String body = postMcp("""
                {"jsonrpc":"2.0","id":1,"method":"foo/bar"}""")
                .andReturn().getResponse().getContentAsString();
        assertThat(body).doesNotContain("\"result\"");
    }

    @Test
    void getIsNotAllowedBecauseWeOfferNoSseStream() throws Exception {
        mvc.perform(get("/mcp").accept(MediaType.TEXT_EVENT_STREAM))
                .andExpect(status().isMethodNotAllowed());
    }
}
