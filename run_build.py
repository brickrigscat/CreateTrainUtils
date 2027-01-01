"""Build helper. Uses proxy settings only when provided by the host environment."""
import os,subprocess,urllib.parse,sys
from pathlib import Path
root=Path(__file__).resolve().parent
env=os.environ.copy()
args=[]
u=urllib.parse.urlparse(env.get('HTTPS_PROXY',''))
if u.hostname and u.port:
 args=[f'-Dhttps.proxyHost={u.hostname}',f'-Dhttps.proxyPort={u.port}',f'-Dhttp.proxyHost={u.hostname}',f'-Dhttp.proxyPort={u.port}']
 # NeoForm Runtime is a Java subprocess, and must also receive host proxy settings.
 env['JAVA_TOOL_OPTIONS']=env.get('JAVA_TOOL_OPTIONS','')+' '+' '.join(args)
gradle=env.get('TRAINUTILS_GRADLE',str(root/('gradlew.bat' if os.name=='nt' else 'gradlew')))
sys.exit(subprocess.call([gradle,*args,*(sys.argv[1:] or ['build']),'--console=plain'],cwd=root,env=env))
