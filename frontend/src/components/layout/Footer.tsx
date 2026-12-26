import { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { Code, Facebook, Twitter, Linkedin, Instagram, Youtube, MessageCircle, Phone, ChevronUp, Globe } from 'lucide-react';

const footerLinks = {
  programs: [
    { label: 'Learning Tracks', href: '/tracks' },
    { label: 'Problem Solving', href: '/problems' },
    { label: 'Contests', href: '/contests' },
    { label: 'Custom Programs', href: '/custom' },
  ],
  learn: [
    { label: 'Get Started', href: '/getting-started' },
    { label: 'Documentation', href: '/docs' },
    { label: 'API Reference', href: '/api-docs' },
    { label: 'Community Forum', href: '/community' },
  ],
  platform: [
    { label: 'Features', href: '/features' },
    { label: 'Pricing', href: '/pricing' },
    { label: 'Integrations', href: '/integrations' },
    { label: 'Status', href: '/status' },
  ],
  company: [
    { label: 'About Us', href: '/about' },
    { label: 'Careers', href: '/careers' },
    { label: 'Blog', href: '/blog' },
    { label: 'Contact', href: '/contact' },
  ],
};

const socialLinks = [
  { icon: Twitter, href: 'https://twitter.com/sodakplatform', label: 'Twitter' },
  { icon: Linkedin, href: 'https://linkedin.com/company/sodak', label: 'LinkedIn' },
  { icon: Facebook, href: 'https://facebook.com/sodakplatform', label: 'Facebook' },
  { icon: Instagram, href: 'https://instagram.com/sodakplatform', label: 'Instagram' },
  { icon: Youtube, href: 'https://youtube.com/@sodakplatform', label: 'YouTube' },
];

export function Footer() {
  const [showScrollTop, setShowScrollTop] = useState(false);

  useEffect(() => {
    const handleScroll = () => setShowScrollTop(window.scrollY > 300);
    window.addEventListener('scroll', handleScroll);
    return () => window.removeEventListener('scroll', handleScroll);
  }, []);

  const scrollToTop = () => {
    window.scrollTo({ top: 0, behavior: 'smooth' });
  };

  return (
    <footer className="bg-surface-950 text-surface-300" role="contentinfo">
      {/* Main Footer Content */}
      <div className="container-main py-16 lg:py-20">
        <div className="grid grid-cols-2 md:grid-cols-4 lg:grid-cols-5 gap-8 lg:gap-12">
          {/* Brand Column */}
          <div className="col-span-2 lg:col-span-1 space-y-6">
            <Link to="/" className="flex items-center gap-2" aria-label="Sodak Platform Home">
              <div className="w-10 h-10 rounded-lg bg-gradient-to-br from-brand-500 to-brand-600 flex items-center justify-center">
                <Code className="w-6 h-6 text-white" strokeWidth={2.5} />
              </div>
              <span className="font-display font-bold text-heading-lg text-white">Sodak</span>
            </Link>
            <p className="text-body-sm text-surface-400 leading-relaxed">
              Empowering developers to master coding skills through structured learning,
              competitive programming, and real-world problem solving.
            </p>
            <div className="flex gap-4">
              {socialLinks.map(({ icon: Icon, href, label }) => (
                <a
                  key={label}
                  href={href}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="w-10 h-10 rounded-lg bg-surface-800/50 border border-surface-700 flex items-center justify-center text-surface-400 hover:text-white hover:bg-brand-600 hover:border-brand-600 transition-all duration-fast"
                  aria-label={label}
                >
                  <Icon className="w-5 h-5" />
                </a>
              ))}
            </div>
          </div>

          {/* Programs Column */}
          <nav aria-label="Programs">
            <h3 className="font-medium text-white text-body-sm uppercase tracking-wider mb-4">Programs</h3>
            <ul className="space-y-3" role="list">
              {footerLinks.programs.map((link) => (
                <li key={link.label}>
                  <Link
                    to={link.href}
                    className="text-body-sm text-surface-400 hover:text-white transition-colors duration-fast"
                  >
                    {link.label}
                  </Link>
                </li>
              ))}
            </ul>
          </nav>

          {/* Learn Column */}
          <nav aria-label="Learn">
            <h3 className="font-medium text-white text-body-sm uppercase tracking-wider mb-4">Learn</h3>
            <ul className="space-y-3" role="list">
              {footerLinks.learn.map((link) => (
                <li key={link.label}>
                  <Link
                    to={link.href}
                    className="text-body-sm text-surface-400 hover:text-white transition-colors duration-fast"
                  >
                    {link.label}
                  </Link>
                </li>
              ))}
            </ul>
          </nav>

          {/* Platform Column */}
          <nav aria-label="Platform">
            <h3 className="font-medium text-white text-body-sm uppercase tracking-wider mb-4">Platform</h3>
            <ul className="space-y-3" role="list">
              {footerLinks.platform.map((link) => (
                <li key={link.label}>
                  <Link
                    to={link.href}
                    className="text-body-sm text-surface-400 hover:text-white transition-colors duration-fast"
                  >
                    {link.label}
                  </Link>
                </li>
              ))}
            </ul>
          </nav>

          {/* Company Column */}
          <nav aria-label="Company">
            <h3 className="font-medium text-white text-body-sm uppercase tracking-wider mb-4">Company</h3>
            <ul className="space-y-3" role="list">
              {footerLinks.company.map((link) => (
                <li key={link.label}>
                  <Link
                    to={link.href}
                    className="text-body-sm text-surface-400 hover:text-white transition-colors duration-fast"
                  >
                    {link.label}
                  </Link>
                </li>
              ))}
            </ul>
          </nav>
        </div>

        {/* Divider */}
        <div className="mt-12 lg:mt-16 pt-8 border-t border-surface-800">
          <div className="flex flex-col md:flex-row md:items-center md:justify-between gap-4">
            {/* Copyright */}
            <p className="text-body-xs text-surface-500">
              © {new Date().getFullYear()} Sodak Platform. All rights reserved.
            </p>

            {/* Legal Links */}
            <div className="flex flex-wrap items-center gap-4 md:gap-6">
              <Link to="/privacy" className="text-body-xs text-surface-500 hover:text-surface-300 transition-colors">
                Privacy Policy
              </Link>
              <Link to="/terms" className="text-body-xs text-surface-500 hover:text-surface-300 transition-colors">
                Terms of Service
              </Link>
              <Link to="/cookies" className="text-body-xs text-surface-500 hover:text-surface-300 transition-colors">
                Cookie Policy
              </Link>
              <span className="text-surface-700">·</span>
              <Link to="/security" className="text-body-xs text-surface-500 hover:text-surface-300 transition-colors">
                Security
              </Link>
            </div>
          </div>
        </div>
      </div>

      {/* Bottom Bar - Trust Indicators */}
      <div className="bg-surface-900/50 border-t border-surface-800 px-4 py-4">
        <div className="container-main flex flex-col sm:flex-row items-center justify-between gap-4">
          <div className="flex flex-wrap items-center gap-4 text-body-xs text-surface-500">
            <span className="flex items-center gap-1.5">
              <span className="w-2 h-2 rounded-full bg-accent-500" />
              Free Demo Class
            </span>
            <span className="flex items-center gap-1.5">
              <span className="w-2 h-2 rounded-full bg-accent-500" />
              No Registration Fee
            </span>
            <span className="flex items-center gap-1.5">
              <span className="w-2 h-2 rounded-full bg-accent-500" />
              100% Placement Assistance
            </span>
          </div>
          <div className="flex items-center gap-3 text-body-xs text-surface-500">
            <span className="flex items-center gap-1.5">
              <Globe className="w-4 h-4" />
              English
            </span>
            <span className="flex items-center gap-1.5">
              <Globe className="w-4 h-4" />
              हिन्दी
            </span>
          </div>
        </div>
      </div>

      {/* Floating Action Buttons */}
      <div className="fixed bottom-6 right-6 z-40 flex flex-col gap-3 lg:hidden">
        <a
          href="https://wa.me/91XXXXXXXXXX"
          target="_blank"
          rel="noopener noreferrer"
          className="w-14 h-14 rounded-full bg-green-500 flex items-center justify-center shadow-card-elevated hover:shadow-card-hover hover:scale-105 transition-all duration-fast animate-bounce-subtle"
          aria-label="Chat on WhatsApp"
        >
          <MessageCircle className="w-7 h-7 text-white" />
        </a>
        <a
          href="tel:+91XXXXXXXXXX"
          className="w-14 h-14 rounded-full bg-brand-600 flex items-center justify-center shadow-card-elevated hover:shadow-card-hover hover:scale-105 transition-all duration-fast"
          aria-label="Call Us"
        >
          <Phone className="w-7 h-7 text-white" />
        </a>
      </div>

      {/* Desktop Floating Actions */}
      <div className="hidden lg:fixed lg:bottom-8 lg:right-8 lg:z-40 flex flex-col gap-3">
        <a
          href="https://wa.me/91XXXXXXXXXX"
          target="_blank"
          rel="noopener noreferrer"
          className="group w-14 h-14 rounded-full bg-green-500 flex items-center justify-center shadow-card-elevated hover:shadow-card-hover hover:scale-105 transition-all duration-fast animate-bounce-subtle"
          aria-label="Chat on WhatsApp"
        >
          <MessageCircle className="w-7 h-7 text-white" />
          <span className="absolute right-full mr-3 px-3 py-1.5 bg-surface-900 text-white text-body-xs rounded-lg whitespace-nowrap opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none">
            Chat on WhatsApp
          </span>
        </a>
        <a
          href="tel:+91XXXXXXXXXX"
          className="group w-14 h-14 rounded-full bg-brand-600 flex items-center justify-center shadow-card-elevated hover:shadow-card-hover hover:scale-105 transition-all duration-fast"
          aria-label="Call Us"
        >
          <Phone className="w-7 h-7 text-white" />
          <span className="absolute right-full mr-3 px-3 py-1.5 bg-surface-900 text-white text-body-xs rounded-lg whitespace-nowrap opacity-0 group-hover:opacity-100 transition-opacity pointer-events-none">
            Call Us
          </span>
        </a>
      </div>

      {/* Scroll to Top */}
      {showScrollTop && (
        <button
          onClick={scrollToTop}
          className="fixed bottom-8 right-8 lg:bottom-28 lg:right-8 z-40 w-12 h-12 rounded-full bg-brand-600 flex items-center justify-center shadow-card-elevated hover:shadow-card-hover hover:scale-105 transition-all duration-fast text-white animate-slide-up"
          aria-label="Scroll to top"
        >
          <ChevronUp className="w-6 h-6" />
        </button>
      )}
    </footer>
  );
}