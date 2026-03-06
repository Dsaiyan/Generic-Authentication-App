import type SignupFormData from "@/models/SignupFormData";


const validateSignup = (data: SignupFormData) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const passwordRegex= /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])/;
  
  if (data.firstName.length < 2) return "First name must be at least 2 characters.";
  if (data.lastName.length < 2) return "Last name must be at least 2 characters.";
  if (!emailRegex.test(data.email)) return "Please enter a valid email address.";
  if (data.password.length > 6 && 
      data.password.length < 16 &&
      !passwordRegex.test(data.password)) {
    return "Password must be between 6 and 64 characters long and Password must contain at least one digit, one lowercase, one uppercase, and one special character.";
  }
  if (!data.gender) return "Please select your gender.";

  return null; // No errors
} 


export default validateSignup