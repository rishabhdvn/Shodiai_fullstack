import React, { useState, useEffect } from 'react';
import { Leaderboard as LeaderboardType, LeaderboardEntry } from '@/utils/api';
import api from '@/utils/api';

interface LeaderboardProps {
  contestId: number;
  refreshInterval?: number; // in milliseconds
}

const Leaderboard: React.FC<LeaderboardProps> = ({ contestId, refreshInterval = 15000 }) => {
  const [leaderboard, setLeaderboard] = useState<LeaderboardType | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(true);
  const [error, setError] = useState<string | null>(null);
  
  const fetchLeaderboard = async () => {
    try {
      const data = await api.getLeaderboard(contestId);
      setLeaderboard(data);
      setError(null);
    } catch (err) {
      console.error('Error fetching leaderboard:', err);
      setError('Failed to load leaderboard');
    } finally {
      setIsLoading(false);
    }
  };
  
  useEffect(() => {
    fetchLeaderboard();
    
    // Set up polling
    const intervalId = setInterval(fetchLeaderboard, refreshInterval);
    
    // Clear interval on component unmount
    return () => clearInterval(intervalId);
  }, [contestId, refreshInterval]);
  
  if (isLoading) {
    return (
      <div className="card bg-white dark:bg-gray-800 shadow-md rounded-lg overflow-hidden p-4 animate-pulse">
        <div className="h-6 bg-gray-200 dark:bg-gray-700 rounded w-1/3 mb-4"></div>
        {[...Array(5)].map((_, i) => (
          <div key={i} className="h-10 bg-gray-100 dark:bg-gray-700 rounded mb-2"></div>
        ))}
      </div>
    );
  }
  
  if (error) {
    return (
      <div className="card bg-white dark:bg-gray-800 shadow-md rounded-lg overflow-hidden">
        <div className="p-4 text-red-500">{error}</div>
        <div className="p-4 border-t border-gray-200 dark:border-gray-700">
          <button 
            onClick={fetchLeaderboard}
            className="btn btn-primary"
          >
            Try Again
          </button>
        </div>
      </div>
    );
  }
  
  if (!leaderboard || leaderboard.entries.length === 0) {
    return (
      <div className="card bg-white dark:bg-gray-800 shadow-md rounded-lg overflow-hidden">
        <div className="bg-gray-50 dark:bg-gray-700 p-4 border-b border-gray-200 dark:border-gray-600">
          <h2 className="text-xl font-semibold">Leaderboard</h2>
        </div>
        <div className="p-4 text-center">
          No participants yet
        </div>
      </div>
    );
  }
  
  return (
    <div className="card bg-white dark:bg-gray-800 shadow-md rounded-lg overflow-hidden">
      <div className="bg-gray-50 dark:bg-gray-700 p-4 border-b border-gray-200 dark:border-gray-600">
        <h2 className="text-xl font-semibold">Leaderboard</h2>
      </div>
      <div className="overflow-x-auto">
        <table className="w-full table-auto">
          <thead className="bg-gray-50 dark:bg-gray-700 text-left">
            <tr>
              <th className="px-4 py-3 text-sm font-medium text-gray-500 dark:text-gray-400">Rank</th>
              <th className="px-4 py-3 text-sm font-medium text-gray-500 dark:text-gray-400">Username</th>
              <th className="px-4 py-3 text-sm font-medium text-gray-500 dark:text-gray-400">Score</th>
              <th className="px-4 py-3 text-sm font-medium text-gray-500 dark:text-gray-400">Problems</th>
            </tr>
          </thead>
          <tbody className="divide-y divide-gray-200 dark:divide-gray-700">
            {leaderboard.entries.map((entry: LeaderboardEntry) => (
              <tr key={entry.id} className="hover:bg-gray-50 dark:hover:bg-gray-700">
                <td className="px-4 py-3 text-sm">
                  <div className={`inline-flex justify-center items-center w-6 h-6 rounded-full
                    ${entry.rank === 1 ? 'bg-yellow-100 text-yellow-800' : 
                      entry.rank === 2 ? 'bg-gray-100 text-gray-800' : 
                      entry.rank === 3 ? 'bg-orange-100 text-orange-800' : ''}`}>
                    {entry.rank}
                  </div>
                </td>
                <td className="px-4 py-3 text-sm font-medium">{entry.username}</td>
                <td className="px-4 py-3 text-sm font-medium text-primary-600">{entry.score}</td>
                <td className="px-4 py-3 text-sm">{entry.problemsSolved}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
};

export default Leaderboard;
