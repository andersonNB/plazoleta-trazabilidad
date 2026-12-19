package com.pragma.trazabilidad.model.constants;

public final class ErrorMessages {

    public static final String ORDER_REQUIRED = "El id del pedido es obligatorio";
    public static final String CLIENT_REQUIRED = "El id del cliente es obligatorio";
    public static final String RESTAURANT_REQUIRED = "El id del restaurante es obligatorio";
    public static final String NEW_STATUS_REQUIRED = "El estado nuevo es obligatorio";
    public static final String ORDER_FROM_OTHER_CLIENT = "El pedido no es tuyo";


    private ErrorMessages() {
    }

}
