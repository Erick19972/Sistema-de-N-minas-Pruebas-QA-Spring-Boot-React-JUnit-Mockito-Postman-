import React from 'react';
import { axiosInstance } from "@utils/axios.config";

const useGetRequest = () => {
    const [loading, setLoading] = React.useState(false);
    const [error, setError] = React.useState(null);
    const [response, setResponse] = React.useState(null);

    const getData = async (url) => {
        setLoading(true);
        setError(null);
        setResponse(null);

        try {
            const res = await axiosInstance.get(url);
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

    return { getData, loading, error, response };
};

export default useGetRequest;