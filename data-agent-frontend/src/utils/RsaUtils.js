
// 密钥对生成 http://web.chacuo.net/netrsakeypair
import {JSEncrypt} from "jsencrypt";

const publicKey = "MIGfMA0GCSqGSIb3DQEBAQUAA4GNADCBiQKBgQDKyFcm3mslFNYBummPy0AEw2U7XNWFt45jdjz6uCa6VRrgt7sPeyAHrN8zbjvHRK002S4+ulQN344ME9qKQ5Sox4ye9bwmHl8ehYfRQYAlo4WyNnapiP4+Ae9TfO2dIDXsJ5DzxA4/fbmxWtgZhqcTdcqntjOUyduUpJqrrtNgiwIDAQAB";
const privateKey  = "MIICcwIBADANBgkqhkiG9w0BAQEFAASCAl0wggJZAgEAAoGBAMrIVybeayUU1gG6aY/LQATDZTtc1YW3jmN2PPq4JrpVGuC3uw97IAes3zNuO8dErTTZLj66VA3fjgwT2opDlKjHjJ71vCYeXx6Fh9FBgCWjhbI2dqmI/j4B71N87Z0gNewnkPPEDj99ubFa2BmGpxN1yqe2M5TJ25Skmquu02CLAgMBAAECf0uDpPDUjbyWsHCe+rCRqprGKOyc+ubQyYrrJ8o2HuCaJhLeWMrAZIJ3M1HzuvnPRAZqL3kslMtAdPq1FK0TKEhdaX5ImGXT63TCuMz3Kp1gglHVOrlSFU2Cgz3nV8aRj6UnaMbUezPUhozxI7zCFoPTX6/RZF2LPxY/MaeaG1ECQQDwqs8YumUD6BjJ0MoVzYKG2Rz0L8X5K3P2r47PGcfKvdeNTYiMemdS1DF1hn8ccmeraKYL5ZjtW7dkQwbXKyD3AkEA17OltyyuEKlH7ycy+akF54fNoJQpsXXQgeYHlsZfavE9pcDreDo/KdYn0KsUbHcSEH/1g5p4c+tfgdNuyfnsDQJAYzWGeaMc0Sd0UH2JUMOO8xe9H8wxyC1peF+WdzkhayonGVDE4WP0A+kFGnV/ILLomXhiOrVC/VW5m9Mllr1osQJAY1xosLlPMXOZJEwtSh4XDzFagmbd0dZQhxXcVxLoL04TNMBqd4Z1RCNXUeMM1G4BD0KyaL4GUHeTFi28MiQDHQJAOlxsbYirK71OQmKMHq3CGFE4STF7909d31H/3xnheIdDHVkf0WwdL/tcEbyDb6nw0GB6hYHXjsQ5Cb0zU9Le5A==";


// 加密
export function encrypt(txt) {
    const encryptor = new JSEncrypt()
    encryptor.setPublicKey(publicKey) // 设置公钥
    return encryptor.encrypt(txt) // 对数据进行加密
}

// 解密
export function decrypt(txt) {
    const encryptor = new JSEncrypt()
    encryptor.setPrivateKey(privateKey) // 设置私钥
    return encryptor.decrypt(txt) // 对数据进行解密
}