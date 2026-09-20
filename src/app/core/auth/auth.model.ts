// auth.model.ts
export interface JwtPayload {
  sub: string;
  roles: string[];
  exp: number;
}
