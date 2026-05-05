package com.function;

import com.microsoft.azure.functions.ExecutionContext;
import com.microsoft.azure.functions.HttpMethod;
import com.microsoft.azure.functions.HttpRequestMessage;
import com.microsoft.azure.functions.HttpResponseMessage;
import com.microsoft.azure.functions.HttpStatus;
import com.microsoft.azure.functions.annotation.AuthorizationLevel;
import com.microsoft.azure.functions.annotation.FunctionName;
import com.microsoft.azure.functions.annotation.HttpTrigger;
import com.microsoft.azure.functions.annotation.*;
import com.microsoft.azure.functions.*;
import com.azure.messaging.eventgrid.EventGridPublisherClient;
import com.azure.messaging.eventgrid.EventGridEvent;
import com.azure.messaging.eventgrid.EventGridPublisherClientBuilder;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.function.model.Usuario;

import java.util.HashMap;
import java.util.Map;

import com.azure.core.credential.AzureKeyCredential;
import com.azure.core.util.BinaryData;

public class Function {

    @FunctionName("PublishEvent")
    public HttpResponseMessage run(
            @HttpTrigger(name = "req", methods = {
                    HttpMethod.POST }, authLevel = AuthorizationLevel.FUNCTION) HttpRequestMessage<String> request,
            final ExecutionContext context) {

        String eventGridTopicEndpoint = "https://library-eventgrid.eastus-1.eventgrid.azure.net/api/events";
        String eventGridTopicKey = "5DyKhtFPxeEP2sERtHgxfswUALFAmA2OwZthREY8JHEC4wqPBeqaJQQJ99CEACYeBjFXJ3w3AAABAZEGyvy1";

        try {
            ObjectMapper mapper = new ObjectMapper();
            String body = request.getBody();
            Usuario usuario = mapper.readValue(body, Usuario.class);

            EventGridPublisherClient<EventGridEvent> client = new EventGridPublisherClientBuilder()
                    .endpoint(eventGridTopicEndpoint)
                    .credential(new AzureKeyCredential(eventGridTopicKey))
                    .buildEventGridEventPublisherClient();

            Map<String, Object> usuarioCreadoData = new HashMap<>();
            usuarioCreadoData.put("idUsuario", usuario.getIdUsuario());
            usuarioCreadoData.put("nombre", usuario.getNombre());
            usuarioCreadoData.put("apellido", usuario.getApellido());
            usuarioCreadoData.put("correo", usuario.getCorreo());
            usuarioCreadoData.put("estado", usuario.getEstado());

            EventGridEvent event = new EventGridEvent(
                    "biblioteca/usuarios/" + usuario.getIdUsuario(),
                    "Biblioteca.UsuarioCreado",
                    BinaryData.fromObject(usuarioCreadoData),
                    "1.0");

            client.sendEvent(event);

            return request.createResponseBuilder(HttpStatus.OK)
                    .body("Usuario creado y evento publicado correctamente")
                    .build();

        } catch (Exception e) {
            context.getLogger().severe("Error al publicar evento: " + e.getMessage());

            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al publicar evento: " + e.getMessage())
                    .build();
        }

    }

}