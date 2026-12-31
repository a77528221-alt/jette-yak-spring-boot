// 소스 글자를 직접 읽는 검사용. .ts/.tsx에서 타입만 지워 원래 JavaScript 코드를 돌려준다.
const fs = require('node:fs')
const path = require('node:path')
const frontend = path.resolve(__dirname, '../../frontend')
const ts = require(require.resolve('typescript', { paths: [frontend] }))
const { blankSourceFile } = require(path.join(frontend, 'node_modules/ts-blank-space'))

function stripTypes(source, file) {
  const kind = file.endsWith('x') ? ts.ScriptKind.TSX : ts.ScriptKind.TS
  const options = { languageVersion: ts.ScriptTarget.ESNext }
  // ts-blank-space는 타입 자리를 같은 길이의 공백으로 바꾼다. 원본과 비교해 공백이 된 부분만 잘라낸다.
  const blanked = blankSourceFile(ts.createSourceFile(file, source, options, true, kind), error => {
    throw new Error(`${file}: 지울 수 없는 TypeScript 문법 (${ts.SyntaxKind[error.kind]})`)
  })
  let result = ''
  for (let i = 0; i < source.length; i++) {
    if (blanked[i] === source[i]) { result += source[i]; continue }
    const start = i
    let end = i
    for (let j = i; j < source.length && (blanked[j] !== source[j] || /\s/.test(source[j])); j++) if (blanked[j] !== source[j]) end = j
    // ' as 타입'은 앞의 공백까지, import type 같은 문장은 줄바꿈만 남기고 지움
    if (/^(as|satisfies)\s/.test(source.slice(start, start + 10))) result = result.replace(/[ \t]+$/, '')
    result += blanked.slice(start, end + 1).replace(/[ \t\r\n]/g, '')
    i = end
  }
  return result
}

const readSource = file => stripTypes(fs.readFileSync(file, 'utf8').replace(/\r\n/g, '\n'), file)

module.exports = { stripTypes, readSource }
