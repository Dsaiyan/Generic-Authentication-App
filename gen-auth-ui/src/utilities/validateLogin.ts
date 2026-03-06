import type LoginFormData from "@/models/LoginFormData";


const validateLogin = (data: LoginFormData) => {
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  const passwordRegex= /^(?=.*[a-z])(?=.*[A-Z])(?=.*\d)(?=.*[@$!%*?&])/;

  if (!emailRegex.test(data.email)) return "Please enter a valid email address.";
  if (data.password.length > 6 && 
      data.password.length < 16 &&
      !passwordRegex.test(data.password)) {
    return "Password must be between 6 and 64 characters long and Password must contain at least one digit, one lowercase, one uppercase, and one special character.";
  }


  return null; // No errors
} 
export default validateLogin