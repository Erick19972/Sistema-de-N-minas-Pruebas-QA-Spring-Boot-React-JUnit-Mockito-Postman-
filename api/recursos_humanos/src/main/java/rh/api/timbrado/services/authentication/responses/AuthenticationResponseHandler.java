package rh.api.timbrado.services.authentication.responses;

import  rh.api.timbrado.helpers.ResponseHelper;
import  rh.api.timbrado.services.ResponseHandler;

/**
* AuthenticationResponseHandler
* Clase para handler de exceptions en el servicio de authentication.
* @author  Juan Gamez
* @version 0.0.0.1
* @since   2020-08-01
*/
public class AuthenticationResponseHandler extends ResponseHandler<AuthenticationResponse> {

    /**
     * Handler de exceptions.
     * @param ex exception.
     * @return AuthenticationResponse
     * @see AuthenticationResponse
     */
    @Override
    public AuthenticationResponse handleException(Throwable ex) {
        return ResponseHelper.toAuthenticationResponse(ex);
    }

}
