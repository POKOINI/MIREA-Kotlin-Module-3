import { registerHooks } from 'node:module';
import { pathToFileURL } from 'node:url';
import { existsSync } from 'node:fs';
registerHooks({resolve(specifier, context, next) {
  if (specifier.startsWith('.') && !specifier.endsWith('.js') && context.parentURL?.startsWith(new URL('.', pathToFileURL(process.argv[2])).href)) {
    if (existsSync(new URL(specifier+'.js', context.parentURL))) return next(specifier+'.js', context);
  }
  return next(specifier, context);
}});
if (!process.argv[2]) throw new Error('Pass the absolute path to the unpacked package/index.js');
const m=await import(pathToFileURL(process.argv[2]));
const seed=0xff365e8e;
const roles='primary onPrimary primaryContainer onPrimaryContainer inversePrimary secondary onSecondary secondaryContainer onSecondaryContainer tertiary onTertiary tertiaryContainer onTertiaryContainer error onError errorContainer onErrorContainer background onBackground surface onSurface surfaceVariant onSurfaceVariant surfaceTint inverseSurface inverseOnSurface outline outlineVariant scrim surfaceBright surfaceDim surfaceContainer surfaceContainerHigh surfaceContainerHighest surfaceContainerLow surfaceContainerLowest'.split(' ');
const su={};
for(const dark of [false,true]) {
 const scheme=new m.SchemeTonalSpot(m.Hct.fromInt(seed),dark,0);
 su[dark?'dark':'light']=Object.fromEntries(roles.map(role=>[role,'#'+scheme[role].toString(16).padStart(8,'0').slice(-6).toUpperCase()]));
}
console.log(JSON.stringify({seed:'#365E8E',algorithm:'SchemeTonalSpot',contrast:0,version:'0.4.0',schemes:su}));
