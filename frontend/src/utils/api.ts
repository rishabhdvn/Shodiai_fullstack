import axios from 'axios';

const API_URL = process.env.NEXT_PUBLIC_API_URL || 'http://localhost:8080/api';

export interface Contest {
  id: number;
  title: string;
  description: string;
  startTime: string;
  endTime: string;
  problems: ProblemSummary[];
}

export interface ProblemSummary {
  id: number;
  title: string;
  points: number;
}

export interface Problem {
  id: number;
  title: string;
  description: string;
  points: number;
  timeLimit: number;
  memoryLimit: number;
  publicTestCases: TestCase[];
}

export interface TestCase {
  id: number;
  input: string;
  expectedOutput: string;
}

export interface SubmissionRequest {
  userId: number;
  problemId: number;
  code: string;
  language: string;
}

export interface Submission {
  id: number;
  status: string;
  output: string;
  executionTime: number | null;
  memoryUsed: number | null;
  submittedAt: string;
  judgedAt: string | null;
}

export interface LeaderboardEntry {
  id: number;
  username: string;
  rank: number;
  score: number;
  problemsSolved: number;
}

export interface Leaderboard {
  contestId: number;
  contestTitle: string;
  entries: LeaderboardEntry[];
}

const api = {
  // Contest endpoints
  getContest: async (contestId: number): Promise<Contest> => {
    const response = await axios.get(`${API_URL}/contests/${contestId}`);
    return response.data;
  },
  
  getLeaderboard: async (contestId: number): Promise<Leaderboard> => {
    const response = await axios.get(`${API_URL}/contests/${contestId}/leaderboard`);
    return response.data;
  },
  
  // Submission endpoints
  submitSolution: async (submission: SubmissionRequest): Promise<Submission> => {
    const response = await axios.post(`${API_URL}/submissions`, submission);
    return response.data;
  },
  
  getSubmissionStatus: async (submissionId: number): Promise<Submission> => {
    const response = await axios.get(`${API_URL}/submissions/${submissionId}`);
    return response.data;
  }
};

export default api;
