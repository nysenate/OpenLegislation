import React from 'react'

export default function Footer() {
  return (
    <footer>
      <div className="m-6 flex flex-col">
        <p className="text text--small font-thin mx-auto text-center">
          You can use legislative data from Open Legislation, on this site or through the API, for any purpose,
          including commercial purposes. Because we republish it from official sources, such as the New York State
          Legislative Bill Drafting Commission, it isn't an official source itself. Using it doesn't mean the
          New York State Senate endorses you or your project.
        </p>
        <p className="text text--small font-thin mt-3 mx-auto text-center">
          The <a href="https://www.nysenate.gov/copyright-policy" className="link">New York State Senate copyright
                      policy</a> covers other content on this site. Open Legislation's source code is available under the
                  BSD License and the GPL v3 License.
        </p>
      </div>
    </footer>
  )
}
