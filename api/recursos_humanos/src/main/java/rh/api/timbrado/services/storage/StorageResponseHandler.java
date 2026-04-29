package rh.api.timbrado.services.storage;

import  rh.api.timbrado.helpers.ResponseHelper;
import  rh.api.timbrado.services.ResponseHandler;

/**
 * StorageResponseHandler.
 */
public class StorageResponseHandler extends ResponseHandler<StorageResponse> {

    /**
     * StorageResponse handleException.
     * @param ex
     * @return
    */
    @Override
    public StorageResponse handleException(Throwable ex) {
        return ResponseHelper.toStorageResponse(ex);
    }
}
