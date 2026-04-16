package com.infy.inventrack.service;

import com.infy.inventrack.exception.DuplicateResourceException;
import com.infy.inventrack.exception.ProductNotFoundException;
import com.infy.inventrack.exception.UnauthorizedException;
import com.infy.inventrack.exception.ValidationException;

import java.util.function.Supplier;

public final class ResponseHandler {
    private ResponseHandler() {
    }

    public static String asStatus(Supplier<String> action) {
        try {
            return action.get();
        } catch (UnauthorizedException e) {
            return e.getMessage();
        } catch (DuplicateResourceException e) {
            return "409 - " + e.getMessage();
        } catch (ProductNotFoundException e) {
            return "404 - " + e.getMessage();
        } catch (ValidationException e) {
            return "400 - " + e.getMessage();
        } catch (Exception e) {
            return "500 - Internal server error";
        }
    }
}
