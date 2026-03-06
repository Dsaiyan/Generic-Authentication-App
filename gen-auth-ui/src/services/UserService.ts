import apiClient from "@/config/ApiClient";
import type UserUpdateFormData from "@/models/UserUpdateFormData";


class UserService{
        
    // update user information :
    updateUserInfo = async(formData: UserUpdateFormData) =>{
    
        try {
            // Destructure 'id' and collect the rest of the fields into 'requestDTO'
            const { id, ...rest } = formData;

            // before sending data clean the data send only updated fields
            // Filter out empty strings or nulls so the backend doesn't try to validate them
            const requestDTO = Object.fromEntries(
                Object.entries(rest).filter(([, value]) => {
                    return value !== "" && value !== null && value !== undefined;
                })
            );

            const response = await apiClient.put(`/users/${id}`, requestDTO);
            return response.data; // Return the response data to the caller
            
        } catch (error) {
            console.error("Error during registration:", error);
            throw error;
        }
    }
}

export const userService = new UserService()