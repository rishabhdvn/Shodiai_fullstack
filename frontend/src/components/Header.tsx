import React from 'react';
import Link from 'next/link';

interface HeaderProps {
  title: string;
  username?: string;
}

const Header: React.FC<HeaderProps> = ({ title, username }) => {
  return (
    <header className="bg-gradient-to-r from-primary-600 to-secondary-600 text-white py-4 px-6 shadow-md">
      <div className="container mx-auto flex justify-between items-center">
        <Link href="/" className="text-2xl font-bold">
          Shodh AI Coding Contest
        </Link>
        
        <div className="flex items-center space-x-4">
          <h1 className="text-xl font-semibold">{title}</h1>
          {username && (
            <div className="px-3 py-1 bg-white text-primary-800 rounded-full font-medium">
              {username}
            </div>
          )}
        </div>
      </div>
    </header>
  );
};

export default Header;
