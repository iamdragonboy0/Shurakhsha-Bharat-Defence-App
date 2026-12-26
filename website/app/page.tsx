const repo = "https://github.com/iamdragonboy0/Shurakhsha-Bharat-Defence-App";

export default function Home() {
  return (
    <main>
      <h1>Shurakhsha Bharat Defence</h1>
      <p>Check a link for warning signs before you open it. The check runs on your phone.</p>
      <h2>What it does</h2>
      <p>It points out things such as unencrypted addresses, shortened links and look-alike characters.</p>
      <h2>What it cannot do</h2>
      <p>It cannot prove a link is safe, scan files or remove malware.</p>
      <h2>Get it</h2>
      <p>No APK has been released yet. <a href={repo}>Read the source code</a>.</p>
    </main>
  );
}
