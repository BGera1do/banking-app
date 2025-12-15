export function validateNotBlank(value, fieldName) {
  if (!value || value.trim().length === 0) {
    return `${fieldName} is required`;
  }
  return null;
}

export function validateEmail(email) {
  if (!email || email.trim().length === 0) {
    return "Email is required";
  }
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email)) {
    return "Invalid email format";
  }
  return null;
}

export function validateSize(value, min, max, fieldName) {
  if (!value) {
    return `${fieldName} is required`;
  }
  if (value.length < min) {
    return `${fieldName} must be at least ${min} characters`;
  }
  if (value.length > max) {
    return `${fieldName} must be at most ${max} characters`;
  }
  return null;
}

export function validatePositive(value, fieldName) {
  if (value === null || value === undefined) {
    return `${fieldName} is required`;
  }
  if (value <= 0) {
    return `${fieldName} must be positive`;
  }
  return null;
}

export function validateNotNull(value, fieldName) {
  if (value === null || value === undefined) {
    return `${fieldName} is required`;
  }
  return null;
}

export function validateUsername(username) {
  return validateSize(username, 3, 50, "Username");
}

export function validatePassword(password) {
  if (!password || password.length === 0) {
    return "Password is required";
  }
  if (password.length < 6) {
    return "Password must be at least 6 characters";
  }
  return null;
}

export function validateCreateUserRequest(data) {
  const errors = [];

  const usernameError = validateUsername(data.username);
  if (usernameError) errors.push({ field: "username", message: usernameError });

  const passwordError = validatePassword(data.password);
  if (passwordError) errors.push({ field: "password", message: passwordError });

  const firstNameError = validateNotBlank(data.firstName, "First name");
  if (firstNameError)
    errors.push({ field: "firstName", message: firstNameError });

  const lastNameError = validateNotBlank(data.lastName, "Last name");
  if (lastNameError) errors.push({ field: "lastName", message: lastNameError });

  const emailError = validateEmail(data.email);
  if (emailError) errors.push({ field: "email", message: emailError });

  return {
    isValid: errors.length === 0,
    errors,
  };
}

export function validateUpdateUserRequest(data) {
  const errors = [];

  if (
    data.email !== undefined &&
    data.email !== null &&
    data.email.trim().length > 0
  ) {
    const emailError = validateEmail(data.email);
    if (emailError) errors.push({ field: "email", message: emailError });
  }

  return {
    isValid: errors.length === 0,
    errors,
  };
}

export function validateLoginRequest(data) {
  const errors = [];

  const usernameError = validateNotBlank(data.username, "Username");
  if (usernameError) errors.push({ field: "username", message: usernameError });

  const passwordError = validateNotBlank(data.password, "Password");
  if (passwordError) errors.push({ field: "password", message: passwordError });

  return {
    isValid: errors.length === 0,
    errors,
  };
}

export function validateTransferRequest(data) {
  const errors = [];

  if (!data.sourceAccountId || data.sourceAccountId === 0) {
    errors.push({
      field: "sourceAccountId",
      message: "Source account is required",
    });
  }

  const ibanError = validateNotBlank(data.destinationIban, "Destination IBAN");
  if (ibanError) errors.push({ field: "destinationIban", message: ibanError });

  const amountError = validatePositive(data.amount, "Amount");
  if (amountError) errors.push({ field: "amount", message: amountError });

  return {
    isValid: errors.length === 0,
    errors,
  };
}

export function validateCreditCardRequest(data) {
  const errors = [];

  const salaryError = validatePositive(data.monthlySalary, "Monthly salary");
  if (salaryError)
    errors.push({ field: "monthlySalary", message: salaryError });

  return {
    isValid: errors.length === 0,
    errors,
  };
}

export function validateDebitCardRequest(data) {
  const errors = [];

  if (!data.accountId || data.accountId === 0) {
    errors.push({ field: "accountId", message: "Account ID is required" });
  }

  return {
    isValid: errors.length === 0,
    errors,
  };
}

export function validateChangePasswordRequest(data) {
  const errors = [];

  const currentPasswordError = validateNotBlank(
    data.currentPassword,
    "Current password"
  );
  if (currentPasswordError) {
    errors.push({ field: "currentPassword", message: currentPasswordError });
  }

  const newPasswordError = validatePassword(data.newPassword);
  if (newPasswordError) {
    errors.push({ field: "newPassword", message: newPasswordError });
  }

  return {
    isValid: errors.length === 0,
    errors,
  };
}
