import React from 'react';
import { axiosInstance } from "@utils/axios.config";

const usePostFormRequest = () => {
    const [loading, setLoading] = React.useState(false);
    const [error, setError] = React.useState(null);
    const [response, setResponse] = React.useState(null);

    const postData = async (url, data) => {
        setLoading(true);
        setError(null);
        setResponse(null);

        try {
            const res = await axiosInstance.post(url, data);
            setResponse(res.data);
        } catch (error) {
            const errorMessage = error.response 
                ? `Error: ${error.response.status} - ${error.response.statusText}` 
                : error.message;
            setError(errorMessage);
        } finally {
            setLoading(false);
        }
    };

    return { postData, loading, error, response };
};

export default usePostFormRequest;