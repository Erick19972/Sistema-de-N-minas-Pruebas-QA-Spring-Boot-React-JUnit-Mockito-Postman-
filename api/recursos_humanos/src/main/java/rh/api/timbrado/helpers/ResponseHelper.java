package rh.api.timbrado.helpers;

import java.io.PrintWriter;
import java.io.StringWriter;

import rh.api.timbrado.services.authentication.responses.AuthenticationResponse;

//import mx.com.sw.services.cancelation.responses.CancelationResponse;


import  rh.api.timbrado.services.stamp.responses.StampResponseV1;
import  rh.api.timbrado.services.stamp.responses.StampResponseV2;
import  rh.api.timbrado.services.stamp.responses.StampResponseV3;
import  rh.api.timbrado.services.stamp.responses.StampResponseV4;
import  rh.api.timbrado.services.storage.StorageResponse;
 

/**
* ResponseHelper
* Está clase funciona como un handler de exceptions donde se toma un exception
* y se construye una respuesta de acuerdo al servicio con detalles del error.
*
* @author  Juan Gamez
* @version 0.0.0.1
* @since   2020-08-01
*/
public final class ResponseHelper {
    private static final String STATUS_ERROR = "error";

    /**
    * Constructor de la clase.
    */
    private ResponseHelper() {

    }

    /**
    * Este método obtiene una respuesta de tipo CancelationResponse.
    * @param ex Throwable a ser tratado
    * @return {@link CancelationResponse}
    
    public static CancelationResponse toCancellationResponse(Throwable ex) {
        return new CancelationResponse(STATUS_ERROR, ex.getMessage(), getStackError(ex), null);
    } */

      

    /**
    * Este método obtiene una respuesta de tipo AuthenticationResponse.
    * @param ex Throwable a ser tratado
    * @return {@link AuthenticationResponse}
    */
    public static AuthenticationResponse toAuthenticationResponse(Throwable ex) {
        return new AuthenticationResponse(STATUS_ERROR, ex.getMessage(), getStackError(ex), null);
    }

    /**
    * Este método obtiene una respuesta de tipo StampResponseV1.
    * @param ex Throwable a ser tratado
    * @return {@link StampResponseV1}
    */
    public static StampResponseV1 toStampResponseV1(Throwable ex) {
        return new StampResponseV1(STATUS_ERROR, ex.getMessage(), getStackError(ex), null);
    }

    /**
    * Este método obtiene una respuesta de tipo StampResponseV2.
    * @param ex Throwable a ser tratado
    * @return {@link StampResponseV2}
    */
    public static StampResponseV2 toStampResponseV2(Throwable ex) {
        return new StampResponseV2(STATUS_ERROR, ex.getMessage(), getStackError(ex), null);
    }

    /**
    * Este método obtiene una respuesta de tipo StampResponseV3.
    * @param ex Throwable a ser tratado
    * @return {@link StampResponseV3}
    */
    public static StampResponseV3 toStampResponseV3(Throwable ex) {
        return new StampResponseV3(STATUS_ERROR, ex.getMessage(), getStackError(ex), null);
    }

    /**
    * Este método obtiene una respuesta de tipo StampResponseV4.
    * @param ex Throwable a ser tratado
    * @return {@link StampResponseV4}
    */
    public static StampResponseV4 toStampResponseV4(Throwable ex) {
        return new StampResponseV4(STATUS_ERROR, ex.getMessage(), getStackError(ex), null);
    }
  

    /**
    * Este método obtiene el stacktrace de una exception.
    * @param ex Throwable del cual se obtiene el stacktrace
    * @return String.
    */
    public static String getStackError(Throwable ex) {
        StringWriter stringWriter = new StringWriter();
        PrintWriter printWriter = new PrintWriter(stringWriter);
        ex.printStackTrace(printWriter);
        return stringWriter.toString();
    }
 
 
    /**
     * Este método obtiene una respuesta de tipo StorageResponse.
     * @param ex Throwable a ser tratado
     * @return {@link StorageResponse}
     */
    public static StorageResponse toStorageResponse(Throwable ex) {
        return new StorageResponse(STATUS_ERROR, ex.getMessage(), getStackError(ex), null);
    }
  

    /**
     * Este método obtiene una respuesta de tipo CancelationRetentionResponse.
     * @param ex Throwable a ser tratado
     * @return {@link CancelationRetentionResponse}
     *
    public static CancelationRetResponse toCancelationRetResponse(Throwable ex) {
        return new CancelationRetResponse(STATUS_ERROR, ex.getMessage(), getStackError(ex), null);
    } */
}
