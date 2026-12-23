package tn.enit.touroperateur.booking.client;

import jakarta.ws.rs.core.Response;

final class Errors {
    static RuntimeException map(String service, Response r) {
        String msg = service + " : HTTP " + r.getStatus();
        if (r.getStatus() >= 500) return new RemoteCallException.Technical(msg);
        if (r.getStatus() >= 400) return new RemoteCallException.Business(msg);
        return null;
    }
}
