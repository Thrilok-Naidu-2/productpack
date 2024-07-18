package com.marksandspencer.pack.domain.response;


import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonRootName;
import org.apache.commons.lang3.builder.ToStringBuilder;



@JsonRootName(value = "message")
public class MessageResponse {

    /**
     * The message.
     */
    @JsonProperty
    private String message;

    public MessageResponse() {
    }

    /**
     * Constructor to create a message to send in a controller response.
     *
     * @param message
     *         string representation of message to pass
     */
    public MessageResponse(final String message) {
        setMessage(message);
    }

    //Getters and Setters

    public String getMessage() {
        return message;
    }

    public void setMessage(final String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return new ToStringBuilder(this)
                .append("message", message)
                .toString();
    }
}
