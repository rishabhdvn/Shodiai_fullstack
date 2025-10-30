import React, { useState } from 'react';
import { useRouter } from 'next/router';
import Head from 'next/head';
import Header from '@/components/Header';
import toast from 'react-hot-toast';

export default function Home() {
  const router = useRouter();
  const [contestId, setContestId] = useState<string>('');
  const [username, setUsername] = useState<string>('');
  const [isLoading, setIsLoading] = useState<boolean>(false);
  
  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    
    if (!contestId.trim() || !username.trim()) {
      toast.error('Please fill in all fields');
      return;
    }
    
    setIsLoading(true);
    
    // In a real application, you would verify the contest ID exists
    // and create/validate the user before redirecting
    
    // For now, we'll just navigate to the contest page with the provided information
    router.push({
      pathname: '/contest',
      query: { 
        contestId,
        username
      }
    });
  };
  
  return (
    <>
      <Head>
        <title>Join Coding Contest | Shodh AI</title>
        <meta name="description" content="Join a real-time coding contest on Shodh AI's platform" />
        <link rel="icon" href="/favicon.ico" />
      </Head>
      
      <Header title="Join Contest" />
      
      <main className="container mx-auto px-4 py-8">
        <div className="max-w-md mx-auto">
          <div className="card bg-white dark:bg-gray-800 shadow-lg">
            <div className="p-6">
              <h1 className="text-2xl font-bold mb-6 text-center">Join a Coding Contest</h1>
              
              <form onSubmit={handleSubmit} className="space-y-6">
                <div>
                  <label htmlFor="contestId" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                    Contest ID
                  </label>
                  <input
                    type="text"
                    id="contestId"
                    value={contestId}
                    onChange={(e) => setContestId(e.target.value)}
                    className="input"
                    placeholder="Enter the contest ID"
                    required
                  />
                </div>
                
                <div>
                  <label htmlFor="username" className="block text-sm font-medium text-gray-700 dark:text-gray-300 mb-1">
                    Username
                  </label>
                  <input
                    type="text"
                    id="username"
                    value={username}
                    onChange={(e) => setUsername(e.target.value)}
                    className="input"
                    placeholder="Choose a username"
                    required
                  />
                </div>
                
                <button
                  type="submit"
                  className={`btn btn-primary w-full ${isLoading ? 'opacity-75 cursor-wait' : ''}`}
                  disabled={isLoading}
                >
                  {isLoading ? 'Joining...' : 'Join Contest'}
                </button>
              </form>
            </div>
          </div>
        </div>
      </main>
    </>
  );
}
