// Headers copied from the backend to the browser by the /api proxy. Everything else (notably Set-Cookie) is dropped.
export const PASS_THROUGH_RESPONSE_HEADERS = ["content-type", "content-disposition", "content-length", "x-request-id", "www-authenticate"];
