/**
 * 表单验证工具函数
 */

// 验证邮箱
export const validateEmail = (email) => {
    const regex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/
    return regex.test(email)
}

// 验证手机号
export const validatePhone = (phone) => {
    const regex = /^1[3-9]\d{9}$/
    return regex.test(phone)
}

// 验证身份证号
export const validateIdCard = (idCard) => {
    const regex = /^\d{17}[\dXx]$/
    if (!regex.test(idCard)) return false

    // 验证校验码
    const weights = [7, 9, 10, 5, 8, 4, 2, 1, 6, 3, 7, 9, 10, 5, 8, 4, 2]
    const checksums = ['1', '0', 'X', '9', '8', '7', '6', '5', '4', '3', '2']

    let sum = 0
    for (let i = 0; i < 17; i++) {
        sum += parseInt(idCard.charAt(i)) * weights[i]
    }

    const checksum = checksums[sum % 11]
    return idCard.charAt(17).toUpperCase() === checksum
}

// 验证社会信用代码
export const validateSocialCredit = (code) => {
    const regex = /^[0-9A-HJ-NPQRTUWXY]{2}\d{6}[0-9A-HJ-NPQRTUWXY]{10}$/
    return regex.test(code)
}

// 验证URL
export const validateUrl = (url) => {
    try {
        new URL(url)
        return true
    } catch {
        return false
    }
}

// 验证日期格式
export const validateDate = (dateString) => {
    const date = new Date(dateString)
    return !isNaN(date.getTime())
}

// 验证数字范围
export const validateNumberRange = (value, min, max) => {
    const num = Number(value)
    return !isNaN(num) && num >= min && num <= max
}

// 验证必填字段
export const validateRequired = (value) => {
    return value !== undefined && value !== null && value !== ''
}

// 验证字符串长度
export const validateLength = (value, min, max) => {
    if (!value) return false
    const length = value.length
    return length >= min && length <= max
}

// 验证密码
export const validatePassword = (password) => {
    if (!password) return false
    if (password.length < 6) return false
    if (!/(?=.*[a-zA-Z])(?=.*\d)/.test(password)) return false
    return true
}

// 批量验证字段
export const batchValidate = (validations) => {
    for (const { value, validator, message } of validations) {
        if (!validator(value)) {
            return { valid: false, message }
        }
    }
    return { valid: true, message: '验证通过' }
}