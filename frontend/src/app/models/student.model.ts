export interface Student {
  id?: number;
  username: string;
  level: Level;
  firstName?: string;
  lastName?: string;
  email?: string;
  phone?: string;
  address?: string;
  createdAt?: Date;
  updatedAt?: Date;
}

export enum Level {
  KINDERGARTEN = 'KINDERGARTEN',
  ELEMENTARY_1 = 'ELEMENTARY_1',
  ELEMENTARY_2 = 'ELEMENTARY_2',
  ELEMENTARY_3 = 'ELEMENTARY_3',
  ELEMENTARY_4 = 'ELEMENTARY_4',
  ELEMENTARY_5 = 'ELEMENTARY_5',
  MIDDLE_SCHOOL_6 = 'MIDDLE_SCHOOL_6',
  MIDDLE_SCHOOL_7 = 'MIDDLE_SCHOOL_7',
  MIDDLE_SCHOOL_8 = 'MIDDLE_SCHOOL_8',
  HIGH_SCHOOL_9 = 'HIGH_SCHOOL_9',
  HIGH_SCHOOL_10 = 'HIGH_SCHOOL_10',
  HIGH_SCHOOL_11 = 'HIGH_SCHOOL_11',
  HIGH_SCHOOL_12 = 'HIGH_SCHOOL_12',
  UNDERGRADUATE_1 = 'UNDERGRADUATE_1',
  UNDERGRADUATE_2 = 'UNDERGRADUATE_2',
  UNDERGRADUATE_3 = 'UNDERGRADUATE_3',
  UNDERGRADUATE_4 = 'UNDERGRADUATE_4',
  GRADUATE = 'GRADUATE',
  POSTGRADUATE = 'POSTGRADUATE'
}

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  email: string;
}

export interface LoginResponse {
  token: string;
  type: string;
  username: string;
  expiresIn: number;
}

export interface Page<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
}

export interface ImportResult {
  successCount: number;
  failedCount: number;
  errors: string[];
  message: string;
}
